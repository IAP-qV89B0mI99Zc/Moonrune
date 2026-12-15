from flask import Flask, request, jsonify  
from flask_sqlalchemy import SQLAlchemy
from flask_jwt_extended import create_access_token
from flask_jwt_extended import get_jwt_identity
from flask_jwt_extended import jwt_required
from flask_jwt_extended import JWTManager
from flask_jwt_extended import get_jwt
from flask_bcrypt import Bcrypt
import uuid
from secret_key import SECRET_KET
import datetime
import os

app = Flask(__name__)
app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///./our.db'
app.config['JWT_SECRET_KEY']= SECRET_KET
app.config['JWT_ACCESS_TOKEN_EXPIRES'] =datetime.timedelta(minutes=5)
bcrypt = Bcrypt(app)
jwt = JWTManager(app)
db = SQLAlchemy(app)

# The user class is mainly used to keep track of who owns what word and comment. Since the names are unique, they are used as verification.
class User(db.Model):

    id = db.Column(db.Integer, primary_key = True)
    name = db.Column(db.String, unique = True)
    password = db.Column(db.String)

    def __init__(self, name, password):
        self.name = name
        self.password=bcrypt.generate_password_hash(password).decode('utf-8')

    def to_dict(self):
        return {'id': self.id, 'name':self.name}

# A small class that is just a username and a wordID. It is used to see which user have liked a word.
class Like(db.Model):

    id = db.Column(db.Integer, primary_key = True)
    username = db.Column(db.String, db.ForeignKey('user.name'), nullable=False)
    word_id = db.Column(db.Integer, db.ForeignKey('word.id'), nullable=False) 

# A small class that is just a username and a wordID. It is used to see which user have reported a word.
class Report(db.Model):

    id = db.Column(db.Integer, primary_key = True)
    username = db.Column(db.String, db.ForeignKey('user.name'), nullable=False)
    word_id = db.Column(db.Integer, db.ForeignKey('word.id'), nullable=False) 

# Comments are posted to words, they have the username that created them, the wordID it's connected to and the actual comment.
class Comment(db.Model):

    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String, db.ForeignKey('user.name'), nullable=False)
    word_id = db.Column(db.Integer, db.ForeignKey('word.id'), nullable=False)
    text = db.Column(db.String, nullable=False) 

    def to_dict(self):

        return {'id': self.id, 'username': self.username, 'word_id': self.word_id, 'text': self.text}

# The most important class. This class is a word, it pronunciation, it's meaning, the creator of the word as well as all users who liked or reported it. It also has comments.
class Word(db.Model):

    id = db.Column(db.Integer, primary_key = True)
    text = db.Column(db.String)
    pronunciation = db.Column(db.String)
    meaning = db.Column(db.String)
    creator = db.Column(db.String)
    likes = db.relationship('Like', backref='word', lazy=True)
    reports = db.relationship('Report', backref='word', lazy=True)
    comments = db.relationship('Comment', backref='word', lazy=True)
    naughty = db.Column(db.Boolean, default = False)

    def to_dict(self):
        return {'id':self.id, 'text':self.text, 'pronunciation':self.pronunciation, 'meaning':self.meaning, 'likes':len(self.likes), 'naughty':self.naughty}
   
# Tokens no longer in use
class Blocklist(db.Model):

    id = db.Column(db.Integer, primary_key = True)
    marker = db.Column(db.String)


with app.app_context():
    db.create_all()

@app.route('/user',methods=['POST'])
def create_user():
    if request.is_json: #verify JSON
        data = request.get_json() #retrieve data
        user_name = data["username"]
        password = data["password"]

        u=User.query.filter_by(name=user_name).first() #verify that name is not taken
        if u is not None:
            return jsonify({'status':'fail','message':"username taken"}), 400
        u = User(name=user_name,password=password) #add user to db
        db.session.add(u)
        db.session.commit()
        return jsonify({'status':'success', 'message': 'User created', 'uid':u.id}), 200
    else:
        return jsonify({'status':'fail', 'message':'Not JSON!'}), 400

@app.route('/user/login',methods=['POST'])
def user_login():
    if request.is_json: # Verify JSON
        data = request.get_json() # Retrieve data
        username = data["username"]
        password = data["password"]
        u=User.query.filter_by(name=username).first()

        if u is None: # If no user, 400
            return jsonify({'message':'No such user','status':'fail'}), 400
        if bcrypt.check_password_hash(u.password,password):
            token = create_access_token(identity=u.name)
            return jsonify({'status':'success', 'message' : 'logged in','access_token':token}), 200
        else:
            return jsonify({'message':'wrong password','status':'fail'}),400
    else:
        return jsonify({'message':'not JSON!', 'status':'fail'}),400

@app.route('/user/logout', methods=['DELETE'])
@jwt_required()
def logout():
    jti = get_jwt()['jti']
    jman = Blocklist(marker = jti)
    db.session.add(jman)
    db.session.commit()
    return jsonify({ 'status' : 'success','message':"logged out"}), 200

@jwt.token_in_blocklist_loader
def check_if_token_is_revoked(jwt_header,jwt_payload:dict):
    jti = jwt_payload['jti']
    token_in_blocklist = Blocklist.query.filter_by(marker=jti).first()
    return token_in_blocklist is not None

def unauthorized_callback(callback):
    return "Bad Token",401

@app.route('/user/post/word', methods=['POST'])
@jwt_required()
def post_word():

    if not request.is_json: # Verify JSON
        return jsonify({'status': 'fail', 'message': 'Not JSON!'}), 400

    data = request.get_json() #Retrieve data
    text = data.get('text')
    pronunciation = data.get('pronunciation')
    meaning = data.get('meaning')
    creator = data.get('creator')

    if not text or not pronunciation or not meaning or not creator: #Verify fields
        return jsonify({'status': 'fail', 'message': 'Missing required fields'}), 400

    if text.isspace() or pronunciation.isspace() or meaning.isspace() or creator.isspace():
        return jsonify({'status': 'fail', 'message': 'Blank fields'}), 400

    word = Word(text=text, pronunciation=pronunciation, meaning=meaning, creator=creator) # Add word
    db.session.add(word)
    db.session.commit()

    return jsonify({'status': 'success', 'message': 'Word created', 'word_id': word.id}), 200

@app.route('/user/post/comment/<wordID>', methods=['POST'])
@jwt_required()
def post_comment(wordID):
    if not request.is_json: # Verify JSON
        return jsonify({'status': 'fail', 'message': 'Not JSON!'}), 400

    data = request.get_json() # Retrieve Data
    message = data.get('message')
    username = data.get('user')

    if not message: # Verify message
        return jsonify({'status': 'fail', 'message': 'Message is required'}), 400

    if not username: # Verify username not blank
        return jsonify({'status':'fail', 'message':' No username!'}), 400

    user = User.query.filter_by(name=username).first()
    if not user: # verify user exists
        return jsonify({'status': 'fail', 'message': 'User not found'}), 404

    word = Word.query.get_or_404(wordID)
    comment = Comment(username=username, word_id=wordID, text=message) # add comment to word
    db.session.add(comment)
    db.session.commit()
    return jsonify({'status': 'success', 'message': 'Comment created'}), 200 # Confirm

@app.route('/user/<username>/word/<wordID>/like', methods=['POST'])
@jwt_required()
def like(username, wordID):
    word = Word.query.get_or_404(wordID)

    # Check if the user has already liked the word
    user_like = Like.query.filter_by(username=username, word_id=wordID).first()

    if user_like:  # If the user has already liked the word, remove the like
        db.session.delete(user_like)
        db.session.commit()
        return jsonify({'status': 'success', 'message': 'Like removed'}), 200

    # If the user hasn't liked the word yet, create a new like
    new_like = Like(username=username, word_id=wordID)
    db.session.add(new_like)
    db.session.commit()

    return jsonify({'status': 'success', 'message': 'Word liked'}), 200
   
@app.route('/user/word/get/<wordID>/likes', methods=['GET'])
def get_likes(wordID):
	word = Word.query.get_or_404(wordID)
	return str(len(word.likes)), 200

@app.route('/user/<username>/word/<wordID>/report', methods=['POST'])
@jwt_required()
def report(username, wordID):
    word = Word.query.get_or_404(wordID)

    # Check if the user has already reported the word
    user_report = Report.query.filter_by(username=username, word_id=wordID).first()

    if user_report:  # If the user has already reported the word, remove the report
        db.session.delete(user_report)
        db.session.commit()
        return jsonify({'status': 'success', 'message': 'Unreported'}), 200

    # If the user hasn't reported the word yet, create a new report
    new_report = Report(username=username, word_id=wordID)
    db.session.add(new_report)
    db.session.commit()

    # Check if the word has been reported 10 or more times

    reports = Report.query.filter_by(word_id=wordID).all()

    if len(reports) >= 2 and not word.naughty:
        word.naughty = True
        db.session.commit()

    elif len(reports) < 2 and word.naughty:
        word.naughty = False
        db.session.commit()

    return jsonify({'status': 'success', 'message': 'Reported'}), 200

@app.route('/user/<username>/delete/word/<wordID>', methods=['DELETE'])
@jwt_required()
def delete_word(username, wordID):
    word = Word.query.get_or_404(wordID)

    if word.creator == username: # Since usernames are unique, only the creator can remove remove a word
        db.session.delete(word)
        db.session.commit()
        return jsonify({'status': 'success', 'message': 'Word deleted'}), 200 # Confirm

    else:
        return jsonify({'status': 'fail', 'message': 'You are not the creator of this word'}), 403 # Deny

@app.route('/user/<username>/delete/comment/<commentID>', methods=['DELETE'])
@jwt_required()
def delete_comment(username, commentID):
    comment = Comment.query.get_or_404(commentID)

    if comment.username == username: # Usernames are unique, it is therefore the case that only the creator can delete their own comment.
        db.session.delete(comment)
        db.session.commit()
        return jsonify({'status': 'success', 'message': 'Comment deleted'}), 200

    else:
        return jsonify({'status': 'fail', 'message': 'You are not the author of this comment'}), 403

@app.route('/user/word/<wordID>/comments', methods=['GET'])
def get_word_comments(wordID):

    word = Word.query.get_or_404(wordID) # Get the word
    comments = word.comments # Get the comments
    result = []

    for comment in comments: # turn all comments into dictionaries
        result.append(comment.to_dict())

    return jsonify(result), 200 # return the list

@app.route('/user/search/<query>', methods=['GET'])
def search(query):
    if query.isspace() or not query:
        words = Word.query.all() # Get all words if query is blank
    else:
        words = Word.query.filter(Word.text.contains(query)).all() # Get all words that have the query in them
    result = []

    for word in words: # add each one as a dict to a list

        result.append(word.to_dict()) 

    return jsonify(result), 200 # return the list

if __name__ == '__main__':
    with app.app_context():
        db.create_all()

    app.run(debug = True)

