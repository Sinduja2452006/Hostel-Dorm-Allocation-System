package com.hostel.dao;

import com.hostel.bean.Allocation;
import com.hostel.util.DBUtil;

import java.sql.*;

public class AllocationDAO {

    public int generateAllocationID() {
        String sql = "SELECT NVL(MAX(ALLOCATION_ID), 7000) + 1 FROM ALLOCATION_TBL";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int id = 7001;
            if (rs.next()) {
                id = rs.getInt(1);
            }
            con.commit();
            return id;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean recordAllocation(Allocation alloc, Connection con) throws SQLException {
        String sql = "INSERT INTO ALLOCATION_TBL " +
                     "(ALLOCATION_ID, ROOM_ID, STUDENT_ID, STUDENT_NAME, ALLOCATE_DATE, VACATE_DATE) " +
                     "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, alloc.getAllocationID());
            ps.setString(2, alloc.getRoomID());
            ps.setString(3, alloc.getStudentID());
            ps.setString(4, alloc.getStudentName());
            ps.setDate(5, new java.sql.Date(alloc.getAllocateDate().getTime()));
            if (alloc.getVacateDate() != null) {
                ps.setDate(6, new java.sql.Date(alloc.getVacateDate().getTime()));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    public boolean removeAllocation(int allocationID, Connection con) throws SQLException {
        String sql = "DELETE FROM ALLOCATION_TBL WHERE ALLOCATION_ID = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, allocationID);
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    public Allocation findAllocation(int allocationID) {
        String sql = "SELECT ALLOCATION_ID, ROOM_ID, STUDENT_ID, STUDENT_NAME, " +
                     "ALLOCATE_DATE, VACATE_DATE FROM ALLOCATION_TBL WHERE ALLOCATION_ID = ?";
        try (Connection con = DBUtil.getDBConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, allocationID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Allocation a = new Allocation();
                    a.setAllocationID(rs.getInt("ALLOCATION_ID"));
                    a.setRoomID(rs.getString("ROOM_ID"));
                    a.setStudentID(rs.getString("STUDENT_ID"));
                    a.setStudentName(rs.getString("STUDENT_NAME"));
                    a.setAllocateDate(rs.getDate("ALLOCATE_DATE"));
                    a.setVacateDate(rs.getDate("VACATE_DATE"));
                    con.commit();
                    return a;
                }
            }
            con.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
