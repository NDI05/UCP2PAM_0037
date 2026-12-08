const { body, param } = require('express-validator');
const { isValidCalendarDate, todayInJakarta } = require('../utils/date');

const MAX_MYSQL_INT = 2147483647;

function text(field, label) {
  return body(field)
    .isString().withMessage(`${label} harus berupa teks`).bail()
    .trim()
    .isLength({ min: 1, max: 255 }).withMessage(`${label} harus berisi 1 sampai 255 karakter`);
}

function hewanFields(isUpdate = false) {
  const required = [
    text('nama', 'Nama hewan'),
    text('jenis', 'Jenis hewan'),
    body('harga')
      .custom((value) => typeof value === 'number' || typeof value === 'string')
      .withMessage('Harga harus berupa bilangan bulat').bail()
      .isInt({ min: 1, max: MAX_MYSQL_INT }).withMessage('Harga harus berupa bilangan bulat positif').bail()
      .toInt(),
  ];
  if (isUpdate) required.forEach((field) => field.optional());

  return [
    ...required,
    body('tanggal_lahir').optional()
      .custom((value) => value === null || isValidCalendarDate(value))
      .withMessage('Tanggal lahir harus berupa tanggal kalender YYYY-MM-DD atau null').bail()
      .custom((value) => value === null || value <= todayInJakarta())
      .withMessage('Tanggal lahir tidak boleh melewati hari ini'),
    body('status').optional()
      .isString().withMessage('Status harus berupa teks').bail()
      .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
  ];
}

exports.id = param('id')
  .isInt({ min: 1, max: MAX_MYSQL_INT }).withMessage('ID hewan tidak valid').bail()
  .toInt();
exports.createHewan = hewanFields();
exports.updateHewan = hewanFields(true);
