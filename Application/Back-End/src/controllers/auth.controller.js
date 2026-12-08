const AuthService = require('../services/auth.service');
const { matchedData } = require('express-validator');

exports.register = async (req, res, next) => {
  try {
    const user = await AuthService.register(matchedData(req));
    res.status(201).json({ message: 'Registrasi Berhasil', data: user });
  } catch (error) {
    next(error);
  }
};

exports.login = async (req, res, next) => {
  try {
    const { email, password } = matchedData(req);
    const result = await AuthService.login(email, password);
    res.status(200).json({ message: 'Login Berhasil', ...result });
  } catch (error) {
    next(error);
  }
};
