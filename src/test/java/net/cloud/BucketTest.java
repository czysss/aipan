package net.cloud;


import cn.hutool.core.date.DateUtil;
import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.*;
import com.amazonaws.util.IOUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.models.security.SecurityScheme;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.cloud.enums.FolderEnum;
import net.cloud.mapper.AccountFileMapper;
import net.cloud.model.AccountFileDO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.stream.Stream;


@Slf4j
@SpringBootTest
public class BucketTest {
    @Resource
    private AmazonS3Client amazonS3Client;

    @Autowired
    private AccountFileMapper accountFileMapper;

    /**
     * 判断bucket是否存在
     */
    @Test
    public void testCheckBucketExist() {
        boolean b = amazonS3Client.doesBucketExist("ai-pan");
        log.info("bucket:{}", b);
    }

    /**
     * 创建bucket
     */
    @Test
    public void testCreateBucket() {
        Bucket bucket = amazonS3Client.createBucket("ai-pan1");
        log.info("bucket:{}", bucket);
    }

    /**
     * 删除bucket
     */
    @Test
    public void testDeleteBucket() {
        //如果存储文件则删除不了
        amazonS3Client.deleteBucket("ai-pan1");
    }

    /**
     * 获取全部bucket
     */
    @Test
    public void testListBuckets() {
        List<Bucket> buckets = amazonS3Client.listBuckets();
        for (Bucket bucket : buckets) {
            log.info("bucket name: {}", bucket.getName());
        }
    }

    /**
     * 根据bucket获取bucket详情
     */
    @Test
    public void testGetBucket() {
        String bucketName = "ai-pan2";
        Optional<Bucket> first = amazonS3Client.listBuckets().stream().filter(
                bucket -> bucket.getName().equals(bucketName)
        ).findFirst();

        if (first.isPresent()) {
            Bucket bucket = first.get();
            log.info("bucket:{}", bucket);
        } else {
            log.info("bucket not exist");
        }
    }

    /**
     * 上传单个文件，直接写入文本
     */
    @Test
    public void testUploadFile() {
        PutObjectResult putObjectResult = amazonS3Client.putObject("ai-pan", "a.txt", "hhh");
        log.info("putObject:{}", putObjectResult);
    }

    /**
     * 上传单个文件，直接写入文本
     */
    @Test
    public void testUploadFile2() {
        amazonS3Client.putObject("ai-pan", "test2.txt", new File(""));
    }

    /**
     * 上传文件 包括文件夹路径 不带斜杠 都一样
     */
    @Test
    public void testUploadFileWithDir1() {
        amazonS3Client.putObject("ai-pan", "aa/bb/test3.txt", new File("/Users/chenzheyuzheyu/Desktop/xxl_job.sql"));
    }

    /**
     * 上传文件 包括文件夹路径 带斜杠 都一样
     */
    @Test
    public void testUploadFileWithDir2() {
        amazonS3Client.putObject("ai-pan", "/a/b/test4.txt", new File("/Users/chenzheyuzheyu/Desktop/xxl_job.sql"));
    }

    /**
     * 上传文件，输入流的方式  带上文件元数据
     */
    @Test
    @SneakyThrows
    public void testUploadFileWithMetadata() {
        try (FileInputStream fileInputStream = new FileInputStream("/Users/chenzheyuzheyu/Desktop/xxl_job.sql");) {
            ObjectMetadata objectMetadata = new ObjectMetadata();
            objectMetadata.setContentType("text/plain");
            amazonS3Client.putObject("ai-pan", "/meta/test5.txt", fileInputStream, objectMetadata);
        }
    }

    /**
     * 上传文件，输入流的方式  带上文件元数据
     */
    @Test
    @SneakyThrows
    public void testUploadFileWithMetadata2() {
        try (FileInputStream stream = new FileInputStream("/Users/chenzheyuzheyu/Desktop/xxl_job.sql");) {
            byte[] bytes = IOUtils.toByteArray(stream);
            ObjectMetadata objectMetadata = new ObjectMetadata();
            objectMetadata.setContentType("text/plain");
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bytes);
            // 上传
            amazonS3Client.putObject("ai-pan", "/meta/testIO.txt", byteArrayInputStream, objectMetadata);
        }

    }


    /**
     * 获取文件
     */
    @Test
    @SneakyThrows
    public void testGetObject() {
        try (FileOutputStream fileOutputStream = new FileOutputStream(new File("/Users/chenzheyuzheyu/Desktop/test5.txt"));) {
            S3Object s3Object = amazonS3Client.getObject("ai-pan", "/meta/test5.txt");
            s3Object.getObjectContent().transferTo(fileOutputStream);
        }
    }

    /**
     * 删除文件
     */
    @Test
    public void testDeleteObject() {
        amazonS3Client.deleteObject("ai-pan", "/meta/test5.txt");
    }

    /**
     * 生成文件访问地址
     */
    @Test
    public void testGeneratePresignedUrl() {
        // 预签名url过期时间(ms)
        long PRE_SIGN_URL_EXPIRE = 60 * 10 * 1000L;
        // 计算预签名url的过期日期
        Date expireDate = DateUtil.offsetMillisecond(new Date(), (int) PRE_SIGN_URL_EXPIRE);
        // 创建生成预签名url的请求，并设置过期时间和HTTP方法, withMethod是生成的URL访问方式
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest("ai-pan", "a.txt")
                .withExpiration(expireDate).withMethod(HttpMethod.GET);

        // 生成预签名url
        URL preSignedUrl = amazonS3Client.generatePresignedUrl(request);

        // 输出预签名url
        System.out.println(preSignedUrl.toString());
    }

    @Test
    public void InitMultipartUploadTask() {
        // 定义对象键名
        String objectKey = "/meta/test5.txt";
        // 定义存储桶名称
        String bucket = "ai-pan";

        // 创建对象元数据，并设置内容类型
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("text/plain");

        InitiateMultipartUploadRequest initiateRequest = new InitiateMultipartUploadRequest(bucket, objectKey, metadata);
        InitiateMultipartUploadResult initiateMultipartUploadResult = amazonS3Client.initiateMultipartUpload(initiateRequest);
        String uploadId = initiateMultipartUploadResult.getUploadId();
        System.out.println(uploadId);
    }


    @Test
    public void testGenePreSignedUrls() {
        String uploadId  = "ZDU2YjlhNzMtODE5ZS00YmVkLThhMTAtNWNlZTg2ZGZkN2U4LjYzNTM0MDU5LWM5N2UtNDZiOS1hNTIzLWQ5ZjRlYjA3NjM2YQ";
        // 定义对象键名
        String objectKey = "/meta/test5.txt";
        // 定义存储桶名称
        String bucket = "ai-pan";
        // 定义分片数量，这里设置为4个分片
        int chunkCount = 4;

        // 创建用于存储分片URL的列表
        List<String> partList = new ArrayList<>();

        for (int i = 0; i < chunkCount; ++ i) {
            // 生成预签名的 URL, 设置过期时间，例如 1 小时后
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);
            // 创建生成预签名URL的请求，并指定HTTP方法为PUT
            GeneratePresignedUrlRequest request =
                    new GeneratePresignedUrlRequest(bucket, objectKey, HttpMethod.PUT)
                    .withExpiration(expiration);
            // 添加上传ID和分片编号作为请求参数
            request.addRequestParameter("uploadId", uploadId);
            request.addRequestParameter("partNumber", String.valueOf(i + 1));
            // 生成预签名URL
            URL url = amazonS3Client.generatePresignedUrl(request);
            partList.add(url.toString());
            // 日志输出当前分片的URL列表
            log.info("url:{}", url.toString());
        }
    }


    @Test
    public void mergeMultipartUploadUrls() {
        String uploadId  = "ZDU2YjlhNzMtODE5ZS00YmVkLThhMTAtNWNlZTg2ZGZkN2U4LjYzNTM0MDU5LWM5N2UtNDZiOS1hNTIzLWQ5ZjRlYjA3NjM2YQ";
        // 定义对象键名
        String objectKey = "/meta/test5.txt";
        // 定义存储桶名称
        String bucket = "ai-pan";
        // 定义分片数量，这里设置为4个分片
        int chunkCount = 4;

        // 创建一个列出分片请求对象
        ListPartsRequest listPartsRequest = new ListPartsRequest(bucket, objectKey, uploadId);
        // 获取分片列表
        PartListing partListing = amazonS3Client.listParts(listPartsRequest);
        List<PartSummary> parts = partListing.getParts();

        // 检查分片数量是否与预期一致
        if (parts.size() != chunkCount) {
            throw new RuntimeException("分片数量不一致");
        }

        CompleteMultipartUploadRequest completeMultipartUploadRequest =
                new CompleteMultipartUploadRequest()
                        .withUploadId(uploadId)
                        .withBucketName(bucket)
                        .withKey(objectKey)
                        .withPartETags(parts.stream().map(
                                part -> new PartETag(part.getPartNumber(), part.getETag())).toList());

        CompleteMultipartUploadResult result = amazonS3Client.completeMultipartUpload(completeMultipartUploadRequest);
        log.info("result:{}", result);
    }


    @Test
    public void checkProcessMultipartUpload() {
        String uploadId  = "ZDU2YjlhNzMtODE5ZS00YmVkLThhMTAtNWNlZTg2ZGZkN2U4LjYzNTM0MDU5LWM5N2UtNDZiOS1hNTIzLWQ5ZjRlYjA3NjM2YQ";
        // 定义对象键名
        String objectKey = "/meta/test5.txt";
        // 定义存储桶名称
        String bucket = "ai-pan";
        // 定义分片数量，这里设置为4个分片
        int chunkCount = 4;
        // 检查指定的存储桶中是否存在具有指定对象键名的对象
        boolean b = amazonS3Client.doesObjectExist(bucket, objectKey);
        if (!b) {
            // 未上传完，返回已上传的分片
            ListPartsRequest listPartsRequest = new ListPartsRequest(bucket, objectKey, uploadId);
            PartListing partListing = amazonS3Client.listParts(listPartsRequest);
            List<PartSummary> parts = partListing.getParts();
            // 创建一个结果映射，用于存放上传状态和分片列表
            Map<String,Object> result = new HashMap<>();
            result.put("finished", false);
            result.put("exitPartList", parts);
            //前端可以通过这个判断是否要调用合并merge接口
            log.info("result:{}",result);
            // 遍历并打印每个分片的信息
            for (PartSummary partSummary : parts) {
                System.out.println("getPartNumber：" + partSummary.getPartNumber() + "，getETag=" + partSummary.getETag() + "，getSize= " + partSummary.getSize() + "，getLastModified=" + partSummary.getLastModified());
            }
            // 打印存储桶名称
            System.out.println(partListing.getBucketName());
        }
    }



}
