package com.deakin.lostandfound;

/**
 * Plain old Java object that represents a single Lost or Found advert.
 * I'm using this to shuttle data between the database, the list adapter
 * and the detail screen so I don't have to keep passing a million extras
 * through intents.
 */
public class Item {

    private long id;
    private String postType;     // "Lost" or "Found"
    private String name;
    private String phone;
    private String description;
    private String date;          // user-entered date the item went missing/was found
    private String location;
    private String category;      // Electronics / Pets / Wallets / Documents / Clothing / Other
    private String imagePath;     // path on disk to the picked image (can be null)
    private long timestamp;       // when the post itself was created (millis since epoch)

    public Item() { /* empty for cursor mapping */ }

    public Item(long id, String postType, String name, String phone, String description,
                String date, String location, String category, String imagePath, long timestamp) {
        this.id = id;
        this.postType = postType;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.date = date;
        this.location = location;
        this.category = category;
        this.imagePath = imagePath;
        this.timestamp = timestamp;
    }

    // ---- getters / setters ----

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getPostType() { return postType; }
    public void setPostType(String postType) { this.postType = postType; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
