#!/usr/bin/env python3
"""Enable DEX-like sources in the pulled kotatsu-db (kept in cwd). Diagnostics to stdout."""
import sqlite3

con = sqlite3.connect("kotatsu-db")
rows = con.execute("SELECT source, enabled FROM sources").fetchall()
print("sources total:", len(rows))
print("dex rows:", [r for r in rows if "DEX" in r[0].upper()])
if not any("DEX" in r[0].upper() for r in rows):
    print("sample sources:", [r[0] for r in rows[:25]])
cur = con.execute("UPDATE sources SET enabled=1 WHERE source LIKE '%DEX%'")
print("updated:", cur.rowcount)
con.commit()
print("checkpoint:", con.execute("PRAGMA wal_checkpoint(TRUNCATE)").fetchall())
print("enabled now:", con.execute("SELECT source FROM sources WHERE enabled=1").fetchall()[:10])
con.close()
