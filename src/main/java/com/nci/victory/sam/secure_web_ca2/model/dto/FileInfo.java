package com.nci.victory.sam.secure_web_ca2.model.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class FileInfo {
    String reference;
    String fileName;
    Instant dateCreated;
    FileOwner owner;
    Long size;
    String type;
    byte[] fileData;

    public String getReadableSize() {
        String unit = "B";
        Long num = size;

        if (size > 1024 * 1024) {
            num = size/(1024 * 1024);
            unit = "MB";
        } else if (size > 1024) {
            num = size/1024;
            unit = "KB";
        }

        return "" + num + " " + unit;
    }
}