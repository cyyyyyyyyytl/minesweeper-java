package com.minesweeper.tools;

import javax.sound.sampled.*;
import java.io.File;

public class SoundGenerator {
    public static void main(String[] args) throws Exception {
        String dir = "src/main/resources/sounds/";
        new File(dir).mkdirs();

        generateClick(dir + "click.wav", 200, 0.3);
        generateClick(dir + "flag.wav", 300, 0.2);
        generateExplosion(dir + "explode.wav");
        generateWin(dir + "win.wav");

        System.out.println("音效文件已生成");
    }

    static void generateClick(String path, int freq, double dur) throws Exception {
        int sampleRate = 44100;
        int samples = (int)(sampleRate * dur);
        byte[] data = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double t = (double) i / sampleRate;
            double env = 1.0 - (double) i / samples;
            double val = Math.sin(2 * Math.PI * freq * t) * env * 0.5;
            short s = (short)(val * Short.MAX_VALUE);
            data[i * 2] = (byte)(s & 0xFF);
            data[i * 2 + 1] = (byte)((s >> 8) & 0xFF);
        }
        writeWav(path, data, sampleRate);
    }

    static void generateExplosion(String path) throws Exception {
        int sampleRate = 44100;
        int samples = sampleRate / 2;
        byte[] data = new byte[samples * 2];
        java.util.Random rand = new java.util.Random(42);
        for (int i = 0; i < samples; i++) {
            double t = (double) i / sampleRate;
            double env = Math.exp(-t * 6);
            double noise = rand.nextDouble() * 2 - 1;
            double bass = Math.sin(2 * Math.PI * 60 * t);
            double val = (noise * 0.6 + bass * 0.4) * env * 0.7;
            short s = (short)(Math.max(-1, Math.min(1, val)) * Short.MAX_VALUE);
            data[i * 2] = (byte)(s & 0xFF);
            data[i * 2 + 1] = (byte)((s >> 8) & 0xFF);
        }
        writeWav(path, data, sampleRate);
    }

    static void generateWin(String path) throws Exception {
        int sampleRate = 44100;
        int totalSamples = sampleRate;
        byte[] data = new byte[totalSamples * 2];
        int[] notes = {523, 659, 784, 1047};
        int noteLen = totalSamples / notes.length;
        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / sampleRate;
            int noteIdx = Math.min(i / noteLen, notes.length - 1);
            double freq = notes[noteIdx];
            double noteT = (double)(i % noteLen) / sampleRate;
            double env = Math.exp(-noteT * 4);
            double val = Math.sin(2 * Math.PI * freq * t) * env * 0.4;
            short s = (short)(val * Short.MAX_VALUE);
            data[i * 2] = (byte)(s & 0xFF);
            data[i * 2 + 1] = (byte)((s >> 8) & 0xFF);
        }
        writeWav(path, data, sampleRate);
    }

    static void writeWav(String path, byte[] data, int sampleRate) throws Exception {
        int dataSize = data.length;
        int fileSize = 36 + dataSize;
        byte[] header = new byte[44];

        header[0]='R'; header[1]='I'; header[2]='F'; header[3]='F';
        writeInt(header, 4, fileSize);
        header[8]='W'; header[9]='A'; header[10]='V'; header[11]='E';
        header[12]='f'; header[13]='m'; header[14]='t'; header[15]=' ';
        writeInt(header, 16, 16);
        writeShort(header, 20, (short)1);
        writeShort(header, 22, (short)1);
        writeInt(header, 24, sampleRate);
        writeInt(header, 28, sampleRate * 2);
        writeShort(header, 32, (short)2);
        writeShort(header, 34, (short)16);
        header[36]='d'; header[37]='a'; header[38]='t'; header[39]='a';
        writeInt(header, 40, dataSize);

        java.io.FileOutputStream fos = new java.io.FileOutputStream(path);
        fos.write(header);
        fos.write(data);
        fos.close();
    }

    static void writeInt(byte[] arr, int offset, int val) {
        arr[offset] = (byte)(val & 0xFF);
        arr[offset+1] = (byte)((val>>8) & 0xFF);
        arr[offset+2] = (byte)((val>>16) & 0xFF);
        arr[offset+3] = (byte)((val>>24) & 0xFF);
    }

    static void writeShort(byte[] arr, int offset, short val) {
        arr[offset] = (byte)(val & 0xFF);
        arr[offset+1] = (byte)((val>>8) & 0xFF);
    }
}
