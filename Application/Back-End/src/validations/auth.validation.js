const { body } = require('express-validator');

const email = () => body('email')
  .isString().withMessage('Email harus berupa teks').bail()
  .trim()
  .isEmail().withMessage('Format email salah').bail()
  .toLowerCase();

const password = () => body('password')
  .isString().withMessage('Kata sandi harus berupa teks').bail()
  .notEmpty().withMessage('Kata sandi wajib diisi').bail()
  .custom((value) => Buffer.byteLength(value, 'utf8') <= 72)
  .withMessage('Kata sandi maksimal 72 byte');

exports.register = [
  body('username')
    .isString().withMessage('Username harus berupa teks').bail()
    .trim()
    .isLength({ min: 3, max: 255 }).withMessage('Username harus berisi 3 sampai 255 karakter')
    .custom((value) => !/\s/.test(value)).withMessage('Username tidak boleh mengandung spasi'),
  email(),
  password().isLength({ min: 8 }).withMessage('Kata sandi minimal 8 karakter'),
];

exports.login = [email(), password()];
