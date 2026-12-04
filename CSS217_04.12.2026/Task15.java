interface Graphic {
    void display();
    String getDimensions();
}

class HighResImage implements Graphic {
    private String filename;
    private String dimensions;

    public HighResImage(String filename) {
        this.filename = filename;
        this.dimensions = "3840x2160";
        System.out.println("Loading heavy image from disk: " + filename);
    }

    public void display() {
        System.out.println("Displaying " + filename);
    }

    public String getDimensions() {
        return dimensions;
    }
}

class ImageProxy implements Graphic {
    private String filename;
    private String cachedDimensions;
    private HighResImage realImage;

    public ImageProxy(String filename, String cachedDimensions) {
        this.filename = filename;
        this.cachedDimensions = cachedDimensions;
    }

    public void display() {
        if (realImage == null) {
            realImage = new HighResImage(filename);
        }
        realImage.display();
    }

    public String getDimensions() {
        return cachedDimensions;
    }
}

public class Task15 {
    public static void main(String[] args) {
        Graphic img = new ImageProxy("photo_4k.png", "3840x2160");
        System.out.println("Dimensions: " + img.getDimensions());
        img.display();
        img.display();
    }
}