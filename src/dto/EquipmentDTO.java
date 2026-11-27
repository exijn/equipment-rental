package dto;

public class EquipmentDTO {
    private String equipId;
    private String equipName;
    private String category;
    private String location;
    private String status;

    public EquipmentDTO() { }

    public EquipmentDTO(String equipId, String equipName, String category, String location, String status) {
        this.equipId = equipId;
        this.equipName = equipName;
        this.category = category;
        this.location = location;
        this.status = status;
    }

    public String getEquipId() { return equipId; }
    public void setEquipId(String equipId) { this.equipId = equipId; }
    public String getEquipName() { return equipName; }
    public void setEquipName(String equipName) { this.equipName = equipName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
