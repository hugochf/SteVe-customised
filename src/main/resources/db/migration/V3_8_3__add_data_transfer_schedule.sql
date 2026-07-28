-- Recurring ("interval") DataTransfer schedules.
--
-- Unlike GetDiagnostics -- where the charge point uploads to the FTP server itself -- the DataTransfer
-- reply comes back to SteVe inside the response. SteVe therefore archives it, see
-- de.rwth.idsg.steve.service.DataTransferScheduleService and FtpArchiveWriter.
--
-- The reply history lives on the FTP server, NOT here. The last_reply_* / last_archive_* columns are
-- operational state for the UI only.

CREATE TABLE data_transfer_schedule (
  data_transfer_schedule_pk INT NOT NULL AUTO_INCREMENT,
  charge_box_id varchar(255) NOT NULL,

  -- the DataTransfer.req payload, stored and sent verbatim (vendors may use non-JSON quoting)
  vendor_id varchar(255) NOT NULL,
  message_id varchar(255) NULL,
  data TEXT NULL,

  -- archive destination, e.g. ftp://user:pass@host:21/log/
  ftp_url varchar(500) NOT NULL,

  interval_in_seconds INT NOT NULL,
  active_from TIMESTAMP(6) NULL,
  active_until TIMESTAMP(6) NULL,

  enabled TINYINT(1) NOT NULL DEFAULT 1,
  next_fire_at TIMESTAMP(6) NULL,
  last_fired_at TIMESTAMP(6) NULL,
  last_task_id INT NULL,
  last_status varchar(255) NULL,
  last_error TEXT NULL,

  -- operational state only; the archive itself is on FTP
  last_reply_at TIMESTAMP(6) NULL,
  last_reply_status varchar(255) NULL,
  last_reply_excerpt varchar(500) NULL,
  last_archive_status varchar(255) NULL,
  last_archive_error TEXT NULL,
  consecutive_failures INT NOT NULL DEFAULT 0,

  created_at TIMESTAMP(6) NOT NULL,
  updated_at TIMESTAMP(6) NOT NULL,

  PRIMARY KEY (data_transfer_schedule_pk)
);

ALTER TABLE `data_transfer_schedule`
ADD UNIQUE `UQ_data_transfer_schedule_charge_box_id` (`charge_box_id`);

ALTER TABLE `data_transfer_schedule`
ADD INDEX `IDX_data_transfer_schedule_due` (`enabled`, `next_fire_at`);

ALTER TABLE `data_transfer_schedule`
ADD CONSTRAINT `FK_data_transfer_schedule_charge_box_id`
FOREIGN KEY (`charge_box_id`) REFERENCES `charge_box` (`charge_box_id`) ON DELETE CASCADE ON UPDATE NO ACTION;
