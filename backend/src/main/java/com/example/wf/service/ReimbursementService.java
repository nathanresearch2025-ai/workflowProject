package com.example.wf.service;

import com.example.wf.model.Reimbursement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Service
public class ReimbursementService {

    public static final String STATUS_PROCESSING = "审批中";
    public static final String STATUS_APPROVED   = "已通过";
    public static final String STATUS_REJECTED   = "已驳回";

    @Autowired
    private JdbcTemplate jdbc;

    private static final RowMapper<Reimbursement> ROW = (rs, i) -> new Reimbursement(
            rs.getLong("id"),
            rs.getBigDecimal("money"),
            rs.getString("reason"),
            rs.getString("applicant"),
            rs.getString("proc_ins_id"),
            rs.getString("status"),
            rs.getTimestamp("create_time"),
            rs.getTimestamp("update_time")
    );

    public Long create(BigDecimal money, String reason, String applicant, String procInsId) {
        jdbc.update(
                "INSERT INTO t_reimbursement (money, reason, applicant, proc_ins_id, status) VALUES (?, ?, ?, ?, ?)",
                money, reason, applicant, procInsId, STATUS_PROCESSING);
        return jdbc.queryForObject(
                "SELECT id FROM t_reimbursement WHERE proc_ins_id = ?", Long.class, procInsId);
    }

    public Reimbursement findByProcInsId(String procInsId) {
        List<Reimbursement> list = jdbc.query(
                "SELECT * FROM t_reimbursement WHERE proc_ins_id = ?", ROW, procInsId);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Reimbursement> findByApplicant(String applicant) {
        return jdbc.query(
                "SELECT * FROM t_reimbursement WHERE applicant = ? ORDER BY create_time DESC",
                ROW, applicant);
    }

    public void updateStatus(String procInsId, String status) {
        jdbc.update("UPDATE t_reimbursement SET status = ?, update_time = ? WHERE proc_ins_id = ?",
                status, new Timestamp(System.currentTimeMillis()), procInsId);
    }
}
