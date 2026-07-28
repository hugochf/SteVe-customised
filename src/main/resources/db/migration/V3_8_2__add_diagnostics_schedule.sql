-- Recurring ("interval") Get Diagnostics schedules.
--
-- OCPP has no native periodic GetDiagnostics: the message is strictly one-shot. The interval is
-- therefore driven server-side by de.rwth.idsg.steve.service.DiagnosticsScheduleService, which
-- polls this table and dispatches a normal GetDiagnostics when a row falls due.

CREATE TABLE diagnostics_schedule (
  diagnostics_schedule_pk INT NOT NULL AUTO_INCREMENT,
  charge_box_id varchar(255) NOT NULL,

  -- passed through into every GetDiagnostics.req
  location varchar(255) NOT NULL,
  retries INT NULL,
  retry_interval INT NULL,

  -- the schedule itself
  interval_in_seconds INT NOT NULL,
  active_from TIMESTAMP(6) NULL,
  active_until TIMESTAMP(6) NULL,

  -- runtime state
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  next_fire_at TIMESTAMP(6) NULL,
  last_fired_at TIMESTAMP(6) NULL,
  last_task_id INT NULL,
  last_status varchar(255) NULL,
  last_error TEXT NULL,

  -- upload outcome, derived from charge_box.diagnostics_status (DiagnosticsStatusNotification)
  consecutive_failures INT NOT NULL DEFAULT 0,
  awaiting_upload_since TIMESTAMP(6) NULL,
  last_upload_status varchar(255) NULL,

  created_at TIMESTAMP(6) NOT NULL,
  updated_at TIMESTAMP(6) NOT NULL,

  PRIMARY KEY (diagnostics_schedule_pk)
);

ALTER TABLE `diagnostics_schedule`
ADD UNIQUE `UQ_diagnostics_schedule_charge_box_id` (`charge_box_id`);

ALTER TABLE `diagnostics_schedule`
ADD INDEX `IDX_diagnostics_schedule_due` (`enabled`, `next_fire_at`);

ALTER TABLE `diagnostics_schedule`
ADD CONSTRAINT `FK_diagnostics_schedule_charge_box_id`
FOREIGN KEY (`charge_box_id`) REFERENCES `charge_box` (`charge_box_id`) ON DELETE CASCADE ON UPDATE NO ACTION;
