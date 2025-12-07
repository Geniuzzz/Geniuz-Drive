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
}