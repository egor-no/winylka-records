package winylka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductDTO {

    private int id;

    private String artist;
    private String name;

    private String catNo;
    private String format;
    private String note;
    private String img;

    private BigDecimal price;

    private String description;

    private Integer stockQuantity;

    private Integer reservedQuantity = 0;

    public ProductDTO() {
    }

    public ProductDTO(int id, String artist, String name, String catNo, String format, String note, String img, BigDecimal price, String description, Integer stockQuantity) {
        this.id = id;
        this.artist = artist;
        this.name = name;
        this.catNo = catNo;
        this.format = format;
        this.note = note;
        this.img = img;
        this.price = price;
        this.description = description;
        this.stockQuantity = stockQuantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCatNo() {
        return catNo;
    }

    public void setCatNo(String catNo) {
        this.catNo = catNo;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal  price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStockQuantity() {return stockQuantity;}

    public void setStockQuantity(Integer stockQuantity) {this.stockQuantity = stockQuantity;}

    public boolean isInStock() {return getAvailableQuantity() > 0;}

    public int getAvailableQuantity() {
        int stock = stockQuantity == null ? 0 : stockQuantity;
        int reserved = reservedQuantity == null ? 0 : reservedQuantity;

        return stock - reserved;
    }

    public Integer getReservedQuantity() {return reservedQuantity;}

    public void setReservedQuantity(Integer reservedQuantity) {this.reservedQuantity = reservedQuantity;}
}
