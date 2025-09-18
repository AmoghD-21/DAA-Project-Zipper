package com.project.compressionbot.algorithms.huffman;

import java.io.*;
import java.util.*;

public class HuffmanDecoder {
    private static class Node implements Comparable<Node>, Serializable {
        byte value; long freq;
        Node left,right;
        Node(byte v,long f){value=v;freq=f;}
        Node(Node l,Node r){left=l;right=r;freq=l.freq+r.freq;}
        boolean isLeaf(){return left==null&&right==null;}
        public int compareTo(Node o){return Long.compare(freq,o.freq);}
    }

    public byte[] decompress(byte[] input) throws Exception {
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(input));
        long[] freq = (long[]) ois.readObject();
        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (int i=0;i<256;i++) if (freq[i]>0) pq.add(new Node((byte)i,freq[i]));
        while (pq.size()>1) pq.add(new Node(pq.poll(),pq.poll()));
        Node root = pq.poll();

        int bitCount = ois.readInt();
        byte[] bits = ois.readAllBytes();
        BitSet bitset = BitSet.valueOf(bits);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Node cur = root;
        for (int i=0;i<bitCount;i++) {
            cur = bitset.get(i)?cur.right:cur.left;
            if (cur.isLeaf()) { out.write(cur.value); cur=root; }
        }
        return out.toByteArray();
    }
}
