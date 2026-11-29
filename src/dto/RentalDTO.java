package dto;

import java.sql.Date;

public class RentalDTO {
    private long rentalId;
    private String memberId;
    private String equipId;
    private Date rentalDate;
    private Date dueDate;
    private Date returnDate;
    private String memberName;
    private String equipName;
    private String rentalStatus;

    public RentalDTO() { }

    public RentalDTO(long rentalId, String memberId, String equipId, Date rentalDate, Date dueDate,
            Date returnDate, String memberName, String equipName, String rentalStatus) {
        this.rentalId = rentalId;
        this.memberId = memberId;
        this.equipId = equipId;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.memberName = memberName;
        this.equipName = equipName;
        this.rentalStatus = rentalStatus;
    }

    public long getRentalId() { return rentalId; }
    public void setRentalId(long rentalId) { this.rentalId = rentalId; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getEquipId() { return equipId; }
    public void setEquipId(String equipId) { this.equipId = equipId; }
    public Date getRentalDate() { return rentalDate; }
    public void setRentalDate(Date rentalDate) { this.rentalDate = rentalDate; }
    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }
    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getEquipName() { return equipName; }
    public void setEquipName(String equipName) { this.equipName = equipName; }
    public String getRentalStatus() { return rentalStatus; }
    public void setRentalStatus(String rentalStatus) { this.rentalStatus = rentalStatus; }
}
