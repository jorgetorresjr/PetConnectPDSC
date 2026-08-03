package com.PetConnect.DTOs;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateRatingDTO {

    private Long appointmentId;
    private Integer grade;
    private String comment;

    public CreateRatingDTO() {}

    @JsonCreator
    public CreateRatingDTO(
            @JsonProperty("appointmentId") Long appointmentId,
            @JsonProperty("grade") Integer grade,
            @JsonProperty("comment") String comment) {
        this.appointmentId = appointmentId;
        this.grade = grade;
        this.comment = comment;
    }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public Integer getGrade() { return grade; }
    public void setGrade(Integer grade) { this.grade = grade; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
