package com.edt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsResponse {
    private long activeUsers;
    private long students;
    private long teachers;
    private long totalTickets;
    private long modificationTickets;
    private long cancellationTickets;
    private long pendingTickets;
    private long approvedTickets;
    private long rejectedTickets;
    private long totalRooms;
    private long totalCourses;
    private double utilizationRateWeek;
    private double utilizationRateMonth;
    private double utilizationRateYear;
    private java.util.Map<String, Long> userEvolution;
}
