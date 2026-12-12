/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Kael
 */
public class Skill {

    private int providerSkillId;
    private int providerId;
    private String skillName;
    private String skillLogo;
    private String skillDescription;

    public Skill() {
    }

    public Skill(int providerSkillId, int providerId, String skillName) {
        this.providerSkillId = providerSkillId;
        this.providerId = providerId;
        this.skillName = skillName;
    }

    public Skill(int providerSkillId, int providerId,
                 String skillName, String skillLogo,
                 String skillDescription) {

        this.providerSkillId = providerSkillId;
        this.providerId = providerId;
        this.skillName = skillName;
        this.skillLogo = skillLogo;
        this.skillDescription = skillDescription;
    }

    public int getProviderSkillId() {
        return providerSkillId;
    }

    public void setProviderSkillId(int providerSkillId) {
        this.providerSkillId = providerSkillId;
    }

    public int getProviderId() {
        return providerId;
    }

    public void setProviderId(int providerId) {
        this.providerId = providerId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getSkillLogo() {
        return skillLogo;
    }

    public void setSkillLogo(String skillLogo) {
        this.skillLogo = skillLogo;
    }

    public String getSkillDescription() {
        return skillDescription;
    }

    public void setSkillDescription(String skillDescription) {
        this.skillDescription = skillDescription;
    }
}