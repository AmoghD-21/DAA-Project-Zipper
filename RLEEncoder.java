package com.project.compressionbot.algorithms.rle;

import java.io.ByteArrayOutputStream;

public class RLEEncoder {
    public byte[] compress(byte[] input) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (input.length==0) return new byte[0];
        byte prev=input[0]; int count=1;
        for (int i=1;i<input.length;i++) {
            byte b=input[i];
            if (b==prev && count<255) count++;
            else { out.write(prev); out.write(count); prev=b; count=1; }
        }
        out.write(prev); out.write(count);
        return out.toByteArray();
    }
}
