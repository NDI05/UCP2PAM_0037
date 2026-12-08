class HttpError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

function sendError(error, req, res, next) {
  if (res.headersSent) return next(error);
  if (error instanceof HttpError) {
    return res.status(error.status).json({ success: false, message: error.message });
  }
  if (error.type === 'entity.parse.failed') {
    return res.status(400).json({
      success: false,
      message: 'Body JSON tidak valid',
      errors: [{ field: 'body', message: 'Body JSON tidak valid' }],
    });
  }
  if (error.type === 'entity.too.large') {
    return res.status(413).json({ success: false, message: 'Body terlalu besar' });
  }

  console.error('Permintaan gagal:', error.name);
  return res.status(500).json({ success: false, message: 'Terjadi kesalahan pada server' });
}

module.exports = { HttpError, sendError };
