INSERT INTO device (id, name, sector, first_seen, last_seen)
VALUES (
    '8dc76f53-a8c1-43ab-b7e6-52585b06aee7',
    'computador_pessoal',
    'quarto_joao',
    NOW(),
    NOW()
)
ON CONFLICT (id) DO NOTHING;

INSERT INTO device_identity (device_id, mac_address, ip_address, "timestamp")
VALUES (
    '8dc76f53-a8c1-43ab-b7e6-52585b06aee7',
    '00:12:41:95:49:6b',
    '192.168.15.116',
    TIMESTAMP '2026-04-01 09:57:00'
)
ON CONFLICT DO NOTHING;

INSERT INTO device_metrics (device_id, "timestamp", latency_ms, jitter_ms, packet_loss, status)
VALUES (
    '8dc76f53-a8c1-43ab-b7e6-52585b06aee7',
    TIMESTAMP '2026-04-01 09:57:00',
    6.25,
    1.67,
    0.0,
    'online'
)
ON CONFLICT DO NOTHING;
