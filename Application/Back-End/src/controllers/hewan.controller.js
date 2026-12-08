const { matchedData } = require('express-validator');
const HewanService = require('../services/hewan.service');

function bodyPayload(req) {
  return matchedData(req, { locations: ['body'] });
}

exports.getMany = async (req, res, next) => {
  try {
    const data = await HewanService.getAll(req.user.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (error) {
    next(error);
  }
};

exports.getOne = async (req, res, next) => {
  try {
    const data = await HewanService.getById(req.params.id, req.user.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (error) {
    next(error);
  }
};

exports.create = async (req, res, next) => {
  try {
    const data = await HewanService.create(bodyPayload(req), req.user.id);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (error) {
    next(error);
  }
};

exports.update = async (req, res, next) => {
  try {
    const data = await HewanService.update(req.params.id, bodyPayload(req), req.user.id);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (error) {
    next(error);
  }
};

exports.remove = async (req, res, next) => {
  try {
    await HewanService.delete(req.params.id, req.user.id);
    res.json({ success: true, message: 'Data hewan berhasil dihapus' });
  } catch (error) {
    next(error);
  }
};
