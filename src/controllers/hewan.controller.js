const HewanService = require('../services/hewan.service');

exports.getMany = async (req, res) => {
  try {
    const { search, status } = req.query;
    const data = await HewanService.getAll({ search, status });
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message });
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    const status = err.statusCode || 404;
    res.status(status).json({ success: false, message: err.message });
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    const status = err.statusCode || 400;
    res.status(status).json({ success: false, message: err.message });
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    const status = err.statusCode || 400;
    res.status(status).json({ success: false, message: err.message });
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    const status = err.statusCode || 400;
    res.status(status).json({ success: false, message: err.message });
  }
};