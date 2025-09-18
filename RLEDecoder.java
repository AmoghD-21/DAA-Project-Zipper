package com.project.compressionbot.algorithms.rle;

import java.io.ByteArrayOutputStream;

public class RLEDecoder {
    public byte[] decompress(byte[] input) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (input.length%2!=0) throw new IllegalArgumentException("Invalid RLE data");
        for (int i=0;i<input.length;i+=2) {
            byte b=input[i]; int count=Byte.toUnsignedInt(input[i+1]);
            for (int j=0;j<count;j++) out.write(b);
        }
        return out.toByteArray();
    }
}
