create table calendar_source (
  id bigserial primary key,
  group_code varchar(255) not null unique,
  url varchar(2000) not null,
  enabled boolean not null default true,
  last_sync_at timestamptz,
  last_etag varchar(512),
  last_modified timestamptz
);

create table timetable_event (
  id bigserial primary key,
  source_id bigint not null references calendar_source(id),
  uid varchar(512) not null,
  recurrence_id varchar(512),
  start_at timestamptz not null,
  end_at timestamptz not null,
  summary varchar(512),
  location varchar(512),
  description varchar(4000),
  status varchar(32),
  sequence integer,
  last_modified timestamptz,
  constraint uk_event_source_uid_recurrence unique (source_id, uid, recurrence_id)
);

create index ix_event_source_start on timetable_event(source_id, start_at);


insert into calendar_source (group_code, url, enabled)
values (
  'RA2',
  'https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6160,6168,6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01',
  true
);
