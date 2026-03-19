import sys
import os
import mysql.connector

sys.path.append(r'c:\Users\ambat\AndroidStudioProjects\speakwell\backend')
from config import Config

def fix_db():
    try:
        conn = mysql.connector.connect(
            host=Config.DB_HOST,
            user=Config.DB_USER,
            password=Config.DB_PASSWORD,
            database=Config.DB_NAME
        )
        cursor = conn.cursor()
        
        print("--- Current Tables ---")
        cursor.execute("SHOW TABLES")
        for row in cursor.fetchall():
            print(row[0])
            
        print("\n--- Trying to drop users table ---")
        try:
            cursor.execute("DROP TABLE users")
            print("Successfully dropped users table.")
        except Exception as e:
            print(f"Error dropping users: {e}")
            
        print("\n--- Trying to get Datadir ---")
        cursor.execute("SHOW VARIABLES LIKE 'datadir'")
        datadir = cursor.fetchone()[1]
        print(f"Data directory is: {datadir}")
        
        import os
        ibd_path = os.path.join(datadir, 'speakwell', 'users.ibd')
        print(f"Checking if {ibd_path} exists...")
        if os.path.exists(ibd_path):
            print("Trying to remove it...")
            try:
                os.remove(ibd_path)
                print("Removed successfully!")
            except Exception as e:
                print(f"Failed to remove: {e}")
        else:
            print("File not found.")

        conn.commit()
        cursor.close()
        conn.close()
        
    except Exception as e:
        print(f"Connection error: {e}")

if __name__ == "__main__":
    fix_db()
