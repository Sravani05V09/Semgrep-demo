import os
import sqlite3

password = "admin123"

user_id = input("Enter user id: ")
conn = sqlite3.connect("users.db")
cursor = conn.cursor()
cursor.execute("SELECT * FROM users WHERE id = " + user_id)

cmd = input("Enter command: ")
os.system(cmd)

url = "http://example.com"
