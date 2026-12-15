import tempfile
import os
import pytest
import json
import Backend

tokens = []

@pytest.fixture()
def app():
    db_df, name = tempfile.mkstemp()
    Backend.app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///' + str(name)
    Backend.app.config['TESTING'] = True
    with Backend.app.test_client() as client:
        with Backend.app.app_context():
            Backend.db.create_all()
        yield client
    os.close(db_df)
    os.unlink(name)


@pytest.fixture()
def client(app):
    return Backend.app.test_client()


@pytest.fixture()
def runner(app):
    return app.test_cli_runner()

def test_create_user(client):
    response = client.post('/user', json={"username": "test_user", "password": "test_password"})
    assert response.status_code == 200 or response.status_code == 400
    assert response.json['status'] == 'success'
    response = client.post('/user', json={"username": "test_user", "password": "test_password"})
    assert response.status_code == 400

def test_user_login(client):
    response = client.post('/user/login', json={"username": "test_user", "password": "test_password"})
    token = response.json['access_token']
    tokens.append(token)
    assert response.status_code == 200
    assert 'access_token' in response.json


def test_post_word(client):
    header = {'Authorization': 'Bearer {}'.format(tokens[0])}
    response = client.post('/user/post/word', headers=header, json={"text": "test_word", "pronunciation": "test_pronunciation", "meaning": "test_meaning", "creator": "test_user"})
    assert response.status_code == 200
    assert response.json['status'] == 'success'

def test_post_comment(client):
    header = {'Authorization': 'Bearer {}'.format(tokens[0])}
    response = client.post('/user/post/comment/1', headers=header, json={"message": "test_comment", "user": "test_user"})
    assert response.status_code == 200
    assert response.json['status'] == 'success'

def test_like(client):
    header = {'Authorization': 'Bearer {}'.format(tokens[0])}
    client.post('/user/post/word', headers=header, json={"text": "test_word2", "pronunciation": "test_pronunciation", "meaning": "test_meaning", "creator": "test_user"})

    # Like the word
    response = client.post('/user/test_user/word/1/like', headers=header)
    assert response.status_code == 200


    # Unlike the word
    response = client.post('/user/test_user/word/1/like', headers=header)
    assert response.status_code == 200

def test_delete_word(client):
    header = {'Authorization': 'Bearer {}'.format(tokens[0])}
    client.post('/user/post/word', headers=header, json={"text": "test_word3", "pronunciation": "test_pronunciation", "meaning": "test_meaning", "creator": "test_user"})
    response = client.delete('/user/test_user/delete/word/3', headers=header)
    assert response.status_code == 200
    response = client.delete('/user/test_uber/delete/word/2', headers=header)
    assert response.status_code == 403


if __name__ == '__main__':
    pytest.main()