
package com.example.nasaimageday.data;

/**
 * Stores information about a NASA image of the day.
 */
public class NasaImage {

    /** The database ID of the image. */
    public int id;

    /** The date when the NASA image was published. */
    public String date;

    /** The title of the image. */
    public String title;

    /** The URL of the image. */
    public String url;

    /** The URL of the high-resolution image. */
    public String hdUrl;

    /** A description explaining the image. */
    public String explanation;

    /** A personal note saved with the image. */
    public String note;

    /** The local file path where the image is stored. */
    public String localPath;

    /**
     * Creates a NasaImage object with the provided information.
     *
     * @param id the database ID of the image
     * @param date the publication date of the image
     * @param title the title of the image
     * @param url the image URL
     * @param hdUrl the high-resolution image URL
     * @param explanation the image description
     * @param note the personal note
     * @param localPath the local file path of the image
     */
    public NasaImage(int id, String date, String title, String url, String hdUrl,
                     String explanation, String note, String localPath) {
        this.id = id;
        this.date = date;
        this.title = title;
        this.url = url;
        this.hdUrl = hdUrl;
        this.explanation = explanation;
        this.note = note;
        this.localPath = localPath;
    }
}
