package com.project.compressionbot.utils;

import java.io.*;
import java.nio.file.Files;

public class FileUtils {
    public static byte[] readAllBytes(File f) throws IOException {
        return Files.readAllBytes(f.toPath());
    }
    public static void writeBytes(File f, byte[] data) throws IOException {
        try(FileOutputStream fos=new FileOutputStream(f)){fos.write(data);}
    }
    public static File tempFile(String prefix,String suffix) throws IOException {
        return Files.createTempFile(prefix,suffix).toFile();
    }
}
