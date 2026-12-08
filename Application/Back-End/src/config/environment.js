require('dotenv').config({ path: process.env.TERNAKKU_ENV_FILE || '.env' });

function required(name) {
  const value = process.env[name];
  if (!value || !value.trim()) {
    throw new Error(`Konfigurasi ${name} wajib diisi`);
  }
  return value;
}

function port(name, fallback) {
  const value = Number(process.env[name] || fallback);
  if (!Number.isInteger(value) || value < 1 || value > 65535) {
    throw new Error(`Konfigurasi ${name} harus berupa port yang valid`);
  }
  return value;
}

module.exports = {
  host: process.env.HOST || '127.0.0.1',
  port: port('PORT', 3087),
  jwtSecret: required('JWT_SECRET'),
  database: {
    host: required('DB_HOST'),
    port: port('DB_PORT', 3306),
    name: required('DB_NAME'),
    user: required('DB_USER'),
    password: required('DB_PASSWORD'),
  },
};
