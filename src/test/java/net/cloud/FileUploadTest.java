package net.cloud;


import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.cloud.controller.request.MergeChunkRequest;
import net.cloud.controller.request.TaskChunkRequest;
import net.cloud.dto.FileChunkDTO;
import net.cloud.service.FileChunkService;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.FileEntity;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;

@SpringBootTest
@Slf4j
public class FileUploadTest {
    String path = "/Users/chenzheyuzheyu/Desktop/2025Java面试攻略：场景题应试技巧与核心知识点精讲（100万字）.pdf";

    Long accountId = 1955892182783160321L;

    private final String identifier = "abcsdfsd";

    private ArrayList<String> paths = new ArrayList<>();

    private ArrayList<String> urls = new ArrayList<>();

    private final Long partSize = 1024 * 1024 * 5L;
    
    private String uploadId;

    @Autowired
    private FileChunkService fileChunkService;

    @Test
    public void testCreateChunkFiles() {
        File file = new File(path);
        long fileSize = file.length();
        int chunkCount = (int) Math.ceil(fileSize * 1.0 / partSize);
        log.info("创建分片数量是: {} chunks", chunkCount);
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] bytes = new byte[Math.toIntExact(partSize)];
            for (int i = 0; i < chunkCount; ++ i) {
                int read = in.read(bytes);
                String newPath = path + ".part" + (i + 1);
                try (FileOutputStream out = new FileOutputStream(newPath)) {
                    out.write(bytes, 0, read);
                    log.info("创建的分片文件名: {} ({} bytes)", newPath, read);
                    paths.add(newPath);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        testInitFileChunkTask();
    }


    private void testInitFileChunkTask() {
        TaskChunkRequest req = new TaskChunkRequest();
        req.setAccountId(accountId)

                .setFileName("test.pdf")
                .setTotalSize(63214671L)//20552959
                .setChunkSize(partSize)//5242880
                .setIdentifier(identifier);
        FileChunkDTO fileChunkDTO = fileChunkService.initMultipartUploadTask(req);
        uploadId = fileChunkDTO.getUploadId();

        testGetFileChunkUploadUrl();
    }

    private void testGetFileChunkUploadUrl() {
        for (int i = 0; i < paths.size(); ++ i) {
            String uploadUrl = fileChunkService.genePreSignedUrls(accountId, identifier, i + 1);
            log.info("分片上传地址: {}", uploadUrl);
            urls.add(uploadUrl);
        }
        uploadChunk();
    }

    @SneakyThrows
    private void uploadChunk() {
        HttpClient httpClient = HttpClients.createDefault();
        for (int i = 0; i < paths.size(); ++ i) {
            // PUT直接上传到minio
            String url = urls.get(i);
            HttpPut httpPut = new HttpPut(url);
            httpPut.setHeader("Content-Type", "application/octet-stream");
            httpPut.setEntity(new FileEntity(new File(paths.get(i))));
            HttpResponse chunkUploadResp = httpClient.execute(httpPut);
            httpPut.releaseConnection();
        }
    }

    @Test
    public void testMergeFileChunk() {
        MergeChunkRequest req = new MergeChunkRequest();
        req.setAccountId(accountId).setIdentifier(identifier).setParentId(1955892197849100289L);
        fileChunkService.mergeMultipartUploadTask(req);
    }

    @Test
    public void testCheckFileChunkProcess() {
        FileChunkDTO fileChunkDTO = fileChunkService.checkProcessMultipartUpload(accountId, identifier);
        log.info("分片上传进度: {}", fileChunkDTO);
    }
}
