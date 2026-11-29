
public class Item {
    private final String name;
    private double price;
    private final int[] classIds; //0 = scout, 1 = soldier, etc
    private final int itemId;
    private final String quality;
    private String url;


    public Item(String name, double price, int[] classIds, int itemId, String quality) {
        this.name = name;
        this.price = price;
        this.classIds = classIds;
        this.itemId = itemId;
        this.quality = quality;
        this.url = "empty";
    }

    public Item(String name, double price, int[] classIds, int itemId, String quality, String url) {
        this.name = name;
        this.price = price;
        this.classIds = classIds;
        this.itemId = itemId;
        this.quality = quality;
        this.url = url;
    }

    public Item(String name) {
        this.name = name;
        this.price = 0.00;
        this.classIds = new int[]{};
        this.itemId = 0;
        this.quality = "empty";
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int[] getClassIds() {
        return classIds;
    }

    public int getItemId() {
        return itemId;
    }

    public String getQuality() {
        String trimmed = quality.trim();
        if (!trimmed.contains(" ")) {
            return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1);
        } else {
            String[] words = trimmed.split(" ");
            for (int i = 0; i < words.length; i++) {
                words[i] = words[i].substring(0, 1).toUpperCase() + words[i].substring(1);
            }
            return String.join(" ", words);
        }
    }

    public boolean containsClass(int classId) {
        for (int id : this.getClassIds()) {
            if (id == classId) {
                return true;
            }
        }
        return false;
    }

    public String getUrl() {
        return url;
    }

    public void loadURL() {
        this.url = ImageHandler.getWikiURLImage(this.getName());
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getSKU() {
        String skuQuality = switch (this.getQuality()) {
            case "Normal" -> "0";
            case "Genuine" -> "1";
            case "Vintage" -> "3";
            case "Unusual" -> "5";
            case "Strange " -> "11";
            case "Strange Australium" -> "11;australium";
            case "Haunted " -> "13";
            case "Collector's" -> "14";
            default -> "ERROR";
        };
        if (skuQuality.equals("ERROR")) {
            return null;
        }
        return String.format("%d;%s", this.getItemId(),skuQuality);
    }

    public String getQualityAndName() {
        return this.getQuality() + " " + this.getName();
    }

    @Override
    public String toString() {
        if (this.getName().equals("emptyItem")) {
            return "No Item Chosen.";
        } else {
            return String.format("%s %s - Price: %.2f ref", this.getQuality(), this.getName(), this.getPrice());
        }
    }

}



