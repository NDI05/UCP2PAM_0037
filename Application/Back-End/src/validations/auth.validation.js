const { body } = require('express-validator');

const email = () => body('email')
  .isString().withMessage('Email harus berupa teks').bail()
  .trim()
  .isLength({ max: 255 }).withMessage('Email maksimal 255 karakter').bail()
  .isEmail({ ignore_max_length: true }).withMessage('Format email salah').bail()
  .toLowerCase();

const password = () => body('password')
  .isString().withMessage('Kata sandi harus berupa teks').bail()
  .notEmpty().withMessage('Kata sandi wajib diisi').bail()
  .custom((value) => Buffer.byteLength(value, 'utf8') <= 72)
  .withMessage('Kata sandi maksimal 72 byte');

const username = () => body('username')
  .isString().withMessage('Username harus berupa teks').bail()
  .trim()
  .isLength({ min: 3, max: 255 }).withMessage('Username harus berisi 3 sampai 255 karakter').bail()
  .custom((value) => !/\s/.test(value)).withMessage('Username tidak boleh mengandung spasi');

exports.register = [
  username(),
  email(),
  password()
    .custom((value) => Buffer.byteLength(value, 'utf8') >= 8)
    .withMessage('Kata sandi minimal 8 byte'),
];

exports.login = [email(), password()];
