

import sqlite3



# This is for delete all users

def delete_all_users():

    conn = sqlite3.connect("my_medicalShop.db")
    cursor = conn.cursor()

    cursor.execute("DELETE FROM Users")

    conn.commit()
    conn.close()




#This is for spacific user

def delete_spacific_user(user_id):

    conn = sqlite3.connect("my_medicalShop.db")
    cursor = conn.cursor()

    cursor.execute("DELETE FROM Users WHERE user_id =?",(user_id,))

    conn.commit()
    conn.close()



# This is for delete all products

def delete_all_products():

    conn = sqlite3.connect("my_medicalShop.db")
    cursor = conn.cursor()

    cursor.execute("DELETE FROM Products")

    conn.commit()
    conn.close()




#This is for spacific product

def delete_spacific_product(products_id):

    conn = sqlite3.connect("my_medicalShop.db")
    cursor = conn.cursor()

    cursor.execute("DELETE FROM Products WHERE products_id =?",(products_id,))

    conn.commit()
    conn.close()