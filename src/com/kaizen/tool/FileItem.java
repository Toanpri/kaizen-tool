package com.kaizen.tool;

import java.io.File;

/**
 * M1 — wrapper for java.io.File used by FileAdapter.
 * All fields are filled by the constructor.
 */
public class FileItem {
    public final File file;
    public final boolean isDir;
    public final String name;
    public final long size;
    public final long lastModified;
    /** child count for directories; -1 if the listing failed */
    public final int childCount;
    /** v1.1-m1: package name nếu folder này là /Android/data/<package> */
    public String packageName;
    /** v1.1-m1: tên app hiển thị (từ PackageManager) */
    public String appLabel;
    /** v1.1-m1: true nếu item này liệt kê qua Shizuku (cần copy ra cache trước khi mở) */
    public boolean viaShizuku = false;
    /** v1.2-m4: chuỗi quyền từ `ls -la` (vd "-rw-r--r--"), chỉ có khi liệt kê qua Shizuku */
    public String perms;

    public FileItem(File f) {
        this(f, f.isDirectory());
    }

    /**
     * test15 (doi ten lac quan): tao FileItem cho duong dan moi nhung giu
     * isDir cua muc cu — duong dan moi chua ton tai luc cap nhat lac quan
     * (truoc khi doi ten chay) nen f.isDirectory() tra false sai.
     */
    public FileItem(File f, boolean isDir) {
        this.file = f;
        this.isDir = isDir;
        this.name = f.getName();
        this.size = isDir ? 0 : f.length();
        this.lastModified = f.lastModified();
        if (isDir) {
            File[] kids = f.listFiles();
            this.childCount = kids == null ? -1 : kids.length;
        } else {
            this.childCount = -1;
        }
    }

    /** canonical path used as the selection key */
    public String path() {
        // v1.3-m1 FIX (bug B): entry ao trong archive ("archive:/abs/path.zip!/entry")
        // la duong dan TUONG DOI doi voi java.io.File nen getCanonicalPath()
        // ghep them thu muc lam viec vao dau (vd "/archive:/...") lam mat
        // tien to "archive:" -> ThumbnailLoader bo qua hoan toan (khong Toast,
        // khong trich, chi hien icon generic). Tra nguyen chuoi ao khi gap.
        String raw = file.getPath();
        if (raw.startsWith("archive:")) return raw;
        try {
            return file.getCanonicalPath();
        } catch (Exception e) {
            return file.getAbsolutePath();
        }
    }

    /**
     * M2/M3 — virtual entry (e.g. inside an archive). {@code file} is a dummy
     * placeholder built from {@code virtualPath} ("archive:/abs/path.7z!/entry/name")
     * and must never be touched as a real filesystem path. ThumbnailLoader
     * resolves it by extracting the entry to cache first (v1.3-m1), and only
     * falls back to the static icon when that fails.
     */
    public FileItem(String virtualPath, String name, boolean isDir,
                    long size, long lastModified, int childCount) {
        this.file = new File(virtualPath);
        this.isDir = isDir;
        this.name = name;
        this.size = isDir ? 0 : size;
        this.lastModified = lastModified;
        this.childCount = childCount;
    }
}
