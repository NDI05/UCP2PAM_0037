const { UniqueConstraintError } = require('sequelize');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const { db } = require('../models');
const { jwtSecret } = require('../config/environment');
const { HttpError } = require('../http/error');

function publicAccount({ id, username, email }) {
  return { id, username, email };
}

class AuthService {
  static async register({ username, email, password }) {
    const hashedPassword = await bcrypt.hash(password, 10);
    try {
      const user = await db.Account.create({ username, email, password: hashedPassword });
      return publicAccount(user);
    } catch (error) {
      if (error instanceof UniqueConstraintError) {
        throw new HttpError(409, 'Email atau username sudah digunakan');
      }
      throw error;
    }
  }

  static async login(email, password) {
    const user = await db.Account.findOne({ where: { email } });
    if (!user || !(await bcrypt.compare(password, user.password))) {
      throw new HttpError(401, 'Email atau kata sandi salah');
    }

    const token = jwt.sign(
      { id: user.id, username: user.username },
      jwtSecret,
      { algorithm: 'HS256', expiresIn: '1d' }
    );
    return { token, user: publicAccount(user) };
  }
}

module.exports = AuthService;
