package mycraft.yuyears.neofavoriteitems.render;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.nio.file.Path;

/** One user-provided image discovered in the NFI Assets directory. */
public final class CustomAssetEntry {
    private final String id;
    private final String fileName;
    private final String extension;
    private final Path path;
    private final long size;
    private final long modifiedMillis;
    public CustomAssetEntry(String id, String fileName, String extension, Path path, long size, long modifiedMillis) {
        if (id == null || id.trim().isEmpty() || fileName == null || fileName.trim().isEmpty()
            || extension == null || extension.trim().isEmpty() || path == null || size < 0 || modifiedMillis < 0) {
            throw new IllegalArgumentException("Custom asset fields must be present");
        }

        this.id = id;
        this.fileName = fileName;
        this.extension = extension;
        this.path = path;
        this.size = size;
        this.modifiedMillis = modifiedMillis;
    }
    public String id(){ return id; }
    public String fileName(){ return fileName; }
    public String extension(){ return extension; }
    public Path path(){ return path; }
    public long size(){ return size; }
    public long modifiedMillis(){ return modifiedMillis; }
    @Override public int hashCode(){return java.util.Objects.hash(id,fileName,extension,path,size,modifiedMillis);}
    @Override public boolean equals(Object o){if(!(o instanceof CustomAssetEntry))return false; CustomAssetEntry that=(CustomAssetEntry)o;return java.util.Objects.equals(id,that.id) && java.util.Objects.equals(fileName,that.fileName) && java.util.Objects.equals(extension,that.extension) && java.util.Objects.equals(path,that.path) && java.util.Objects.equals(size,that.size) && java.util.Objects.equals(modifiedMillis,that.modifiedMillis);}


}
