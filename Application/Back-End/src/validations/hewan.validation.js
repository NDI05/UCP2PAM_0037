const { body, param } = require('express-validator');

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
    body('tanggal_lahir').optional().custom((value) => {
      if (value === null) return true;
      if (typeof value !== 'string' || !/^[1-9]\d{3}-\d{2}-\d{2}$/.test(value)) return false;
      const date = new Date(`${value}T00:00:00Z`);
      return Number.isFinite(date.getTime()) && date.toISOString().slice(0, 10) === value;
    }).withMessage('Tanggal lahir harus menggunakan format YYYY-MM-DD atau null'),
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
