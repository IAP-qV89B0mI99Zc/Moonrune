from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy

app = Flask(__name__)
app.config["SQLALCHEMY_DATABASE_URI"] = "sqlite:///./our.db"

messages = {}
db = SQLAlchemy(app)



class User(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String, unique=True)
    messages = db.relationship("Message", backref="user",lazy = True)


class Message(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    message = db.Column(db.String)
    user_id = db.Column(db.Integer, db.ForeignKey("user.id"), nullable= False)




@app.route('/')
def hello_world(): 
    return "Have you heard of the hit game among us?" 

@app.route('/<name>/<number>')
def namer(name, number: int):
    return f"You are {name}{number}"

if __name__ == "__main__":
    app.run(debug=True)


@app.route('/add_message',methods=['POST'])
def add_message():
    if request.is_json:
        data = request.get_json()
        user = data["user"]
        message = data["message"]
        messages[user] = message
        return jsonify({"status": "success"})
    else:
        return jsonify({"status": "Fail", "message":"No json data"})


@app.route("/message/<user>",methods=["GET", "PUT"])
def get_message(user):
    return jsonify({"status": "success", "message":messages[user]})



