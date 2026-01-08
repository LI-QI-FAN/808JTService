package com.example.demo808.core;

import com.example.demo808.message.JT808MediaDataPacket;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MediaFileAssembler {

    private static final Map<Long, byte[][]> CACHE = new ConcurrentHashMap<>();
    private static final Map<Long, Integer> COUNT = new ConcurrentHashMap<>();

    public static synchronized void append(JT808MediaDataPacket pkt) throws Exception {

        long mediaId = pkt.getMediaId();
        int total = pkt.getTotalPackets();
        int no = pkt.getPacketNo();

        // ===== 情况1：单包文件（0/0）=====
        if (total == 0 && no == 0) {
            writeSingleFile(mediaId, pkt.getData());
            return;
        }

        // ===== 情况2：非法参数 =====
        if (total <= 0 || no <= 0 || no > total) {
            System.out.println("0801 分包参数非法，丢弃: mediaId=" + mediaId
                    + ", no=" + no + ", total=" + total);
            return;
        }

        // ===== 标准分包 =====
        byte[][] parts = CACHE.computeIfAbsent(mediaId,
                k -> new byte[total][]);

        // 防止 total 不一致
        if (parts.length != total) {
            System.out.println("0801 totalPackets 不一致: mediaId=" + mediaId
                    + ", cacheTotal=" + parts.length + ", pktTotal=" + total);
            return;
        }

        parts[no - 1] = pkt.getData();

        int received = COUNT.merge(mediaId, 1, Integer::sum);

        if (received == total) {
            writeMultipartFile(mediaId, parts);
        }
    }

    private static void writeSingleFile(long mediaId, byte[] data) throws Exception {

        File dir = new File("media");
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, mediaId + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        }

        System.out.println("📸 单包图片接收完成：" + file.getAbsolutePath());
    }

    private static void writeMultipartFile(long mediaId, byte[][] parts) throws Exception {

        CACHE.remove(mediaId);
        COUNT.remove(mediaId);

        File dir = new File("media");
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, mediaId + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            for (byte[] p : parts) {
                if (p != null) {
                    fos.write(p);
                }
            }
        }

        System.out.println("📸 分包图片接收完成：" + file.getAbsolutePath());
    }





    private static void writeFile(long mediaId) {
        byte[][] parts = CACHE.remove(mediaId);
        COUNT.remove(mediaId);

        File dir = new File("media");
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, mediaId + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            for (byte[] p : parts) {
                System.out.println(p);
                fos.write(p);
                System.out.println("写完了一次");
            }
        } catch (FileNotFoundException e) {
            System.out.println("FileNotFoundException");
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("IOException");
            throw new RuntimeException(e);
        }

        System.out.println("📸 图片接收完成：" + file.getAbsolutePath());
    }
}
