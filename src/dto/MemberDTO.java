package dto;

public class MemberDTO {
    private String memberId;
    private String studentNo;
    private Integer cohort;
    private String name;
    private String memberType;
    private String phone;

    public MemberDTO() { }

    public MemberDTO(String memberId, String studentNo, Integer cohort, String name, String memberType, String phone) {
        this.memberId = memberId;
        this.studentNo = studentNo;
        this.cohort = cohort;
        this.name = name;
        this.memberType = memberType;
        this.phone = phone;
    }

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getStudentNo() { return studentNo; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public Integer getCohort() { return cohort; }
    public void setCohort(Integer cohort) { this.cohort = cohort; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMemberType() { return memberType; }
    public void setMemberType(String memberType) { this.memberType = memberType; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
