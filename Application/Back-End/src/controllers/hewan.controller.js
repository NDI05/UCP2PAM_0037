const { matchedData } = require('express-validator');
const HewanService = require('../services/hewan.service');

exports.getMany = async (req, res, next) => {
  try {
    const data = await HewanService.getAll();
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (error) {
    next(error);
  }
};

exports.getOne = async (req, res, next) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (error) {
    next(error);
  }
};

exports.create = async (req, res, next) => {
  try {
    const data = await HewanService.create(matchedData(req, { locations: ['body'] }));
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (error) {
    next(error);
  }
};

exports.update = async (req, res, next) => {
  try {
    const data = await HewanService.update(req.params.id, matchedData(req, { locations: ['body'] }));
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (error) {
    next(error);
  }
};

exports.remove = async (req, res, next) => {
  try {
    await HewanService.delete(req.params.id);
    res.json({ success: true, message: 'Data hewan berhasil dihapus' });
  } catch (error) {
    next(error);
  }
};
