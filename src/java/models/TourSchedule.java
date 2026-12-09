package models;

import java.sql.Date;

public class TourSchedule {
    private int scheduleId;
    private int tourId;
    private String tourTitle;
    private Integer guideId;
    private String guideName;
    private Date departureDate;
    private Date returnDate;
    private int maxSlots;
    private int bookedSlots;
    private String tripStatus; // "NOT_STARTED", "IN_PROGRESS", "COMPLETED", "CANCELLED"

    public TourSchedule() {}

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    public int getTourId() { return tourId; }
    public void setTourId(int tourId) { this.tourId = tourId; }
    public String getTourTitle() { return tourTitle; }
    public void setTourTitle(String tourTitle) { this.tourTitle = tourTitle; }
    public Integer getGuideId() { return guideId; }
    public void setGuideId(Integer guideId) { this.guideId = guideId; }
    public String getGuideName() { return guideName; }
    public void setGuideName(String guideName) { this.guideName = guideName; }
    public Date getDepartureDate() { return departureDate; }
    public void setDepartureDate(Date departureDate) { this.departureDate = departureDate; }
    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }
    public int getMaxSlots() { return maxSlots; }
    public void setMaxSlots(int maxSlots) { this.maxSlots = maxSlots; }
    public int getBookedSlots() { return bookedSlots; }
    public void setBookedSlots(int bookedSlots) { this.bookedSlots = bookedSlots; }
    public String getTripStatus() { return tripStatus; }
    public void setTripStatus(String tripStatus) { this.tripStatus = tripStatus; }
    public int getAvailableSlots() { return maxSlots - bookedSlots; }

    public int getMaxParticipants() { return maxSlots; }
    public void setMaxParticipants(int maxParticipants) { this.maxSlots = maxParticipants; }
    public String getStatus() { return tripStatus; }
    public void setStatus(String status) { this.tripStatus = status; }
}
