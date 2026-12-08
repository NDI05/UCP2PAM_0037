const jwt = require('jsonwebtoken');
const { jwtSecret } = require('../config/environment');
const { HttpError } = require('../http/error');

const authMiddleware = (req, res, next) => {
  const bearer = /^Bearer (\S+)$/i.exec(req.get('authorization') || '');
  if (!bearer) return next(new HttpError(401, 'Token diperlukan'));

  try {
    req.user = jwt.verify(bearer[1], jwtSecret, { algorithms: ['HS256'] });
  } catch {
    return next(new HttpError(403, 'Token tidak valid atau kedaluwarsa'));
  }
  return next();
};

module.exports = authMiddleware;
