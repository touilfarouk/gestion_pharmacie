from flask import Flask, request, jsonify
from flask_cors import CORS
import jwt
import datetime
from functools import wraps

app = Flask(__name__)
CORS(app)
app.config['SECRET_KEY'] = 'your_secret_key'

# Dummy database to store users (in-memory for now)
users = []

# Dummy function to simulate OAuth validation
def validate_oauth_token(provider, token):
    if provider.lower() == "google":
        return {"email": "user@gmail.com", "name": "Google User"} if token == "valid_google_token" else None
    elif provider.lower() == "facebook":
        return {"email": "user@facebook.com", "name": "Facebook User"} if token == "valid_facebook_token" else None
    return None

# Token generation function
def generate_token(email, role):
    payload = {
        "email": email,
        "role": role,
        "exp": datetime.datetime.utcnow() + datetime.timedelta(hours=2)
    }
    return jwt.encode(payload, app.config['SECRET_KEY'], algorithm="HS256")

@app.route('/auth/signup', methods=['POST'])
def signup():
    data = request.json
    name = data.get("name")
    email = data.get("email")
    password = data.get("password")
    role = data.get("role", "customer")

    if not name or not email or not password:
        return jsonify({"error": "All fields are required"}), 400

    for user in users:
        if user["email"] == email:
            return jsonify({"error": "Email already in use"}), 400

    new_user = {"name": name, "email": email, "password": password, "role": role}
    users.append(new_user)

    token = generate_token(email, role)
    return jsonify({"token": token})

@app.route('/auth/login', methods=['POST'])
def login():
    data = request.json
    email = data.get("email")
    password = data.get("password")
    package_name = request.headers.get("X-Package-Name")

    user_type = {
        "com.codewithfk.foodhub": "customer",
        "com.codewithfk.foodhub.restaurant": "owner",
        "com.codewithfk.foodhub.rider": "rider"
    }.get(package_name, "customer")

    for user in users:
        if user["email"] == email and user["password"] == password:
            token = generate_token(email, user_type)
            return jsonify({"token": token})

    return jsonify({"error": "Invalid credentials"}), 401

@app.route('/auth/oauth', methods=['POST'])
def oauth():
    data = request.json
    provider = data.get("provider")
    token = data.get("token")
    role = data.get("type", "customer")

    if not provider or not token:
        return jsonify({"error": "Invalid request"}), 400

    user_info = validate_oauth_token(provider, token)
    if user_info:
        email = user_info["email"]
        name = user_info["name"]
        jwt_token = generate_token(email, role)
        return jsonify({"token": jwt_token})
    else:
        return jsonify({"error": "Invalid token"}), 401

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8080, debug=True)
