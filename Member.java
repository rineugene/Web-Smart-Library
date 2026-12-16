package id.smartlibrary;

import jakarta.persistence.*;

@Entity
@Table(name="members")
public class Member {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=40)
    private String memberCode;
    @Column(nullable=false)
    private String name;
    private String phone;
    private String email;
    private String address;

    public Member() {}
    public Member(String memberCode,String name,String phone,String email,String address) {
        this.memberCode=memberCode; this.name=name; this.phone=phone;
        this.email=email; this.address=address;
    }
    public Long getId(){return id;}
    public String getMemberCode(){return memberCode;}
    public String getName(){return name;}
    public String getPhone(){return phone;}
    public String getEmail(){return email;}
    public String getAddress(){return address;}
    public void setMemberCode(String v){memberCode=v;}
    public void setName(String v){name=v;}
    public void setPhone(String v){phone=v;}
    public void setEmail(String v){email=v;}
    public void setAddress(String v){address=v;}
}
