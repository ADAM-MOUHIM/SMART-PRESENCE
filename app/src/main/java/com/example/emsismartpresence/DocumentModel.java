package com.example.emsismartpresence;

public class DocumentModel {
    private String name;
    private int resId;
    private String fileName;

    public DocumentModel(String name, int resId, String fileName) {
        this.name = name;
        this.resId = resId;
        this.fileName = fileName;
    }

    public String getName() { return name; }
    public int getResId() { return resId; }
    public String getFileName() { return fileName; }
}
