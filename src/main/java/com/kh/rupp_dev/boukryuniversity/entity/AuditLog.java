package com.kh.rupp_dev.boukryuniversity.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Entity
@Table(name = "tbl_audit_log")
@Getter
@Setter
public class AuditLog {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "audit_id", updatable = false, nullable = false)
	private UUID id;

	@Column(name = "table_name", nullable = false)
	private String tableName;

	@Column(name = "record_id")
	private UUID recordId;

	@Column(name = "action")
	private String action;

	@Column(name = "new_data", columnDefinition = "jsonb")
	@JdbcTypeCode(SqlTypes.JSON)
	private Map<String, Object> newData;

	@Column(name = "old_data", columnDefinition = "jsonb")
	@JdbcTypeCode(SqlTypes.JSON)
	private Map<String, Object> oldData;

	@Column(name = "change_at")
	private LocalDateTime changeAt;

}
