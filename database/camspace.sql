-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 19 Des 2026 pada 14.33
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `camspace`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_peminjaman`
--

CREATE TABLE `detail_peminjaman` (
  `id_detail` int(11) NOT NULL,
  `id_peminjaman` int(11) NOT NULL,
  `id_peralatan` int(11) NOT NULL,
  `jumlah` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `detail_peminjaman`
--

INSERT INTO `detail_peminjaman` (`id_detail`, `id_peminjaman`, `id_peralatan`, `jumlah`) VALUES
(1, 1, 1, 1),
(2, 1, 5, 1),
(3, 2, 2, 1),
(4, 3, 9, 1),
(5, 3, 13, 1),
(6, 4, 3, 1),
(7, 5, 6, 1),
(8, 5, 10, 1),
(9, 6, 11, 1),
(10, 7, 4, 1),
(11, 8, 7, 1),
(12, 8, 14, 1),
(13, 9, 12, 1),
(14, 10, 8, 1),
(15, 10, 15, 1),
(16, 11, 1, 1),
(17, 11, 16, 1),
(18, 12, 2, 1),
(19, 12, 17, 1),
(20, 13, 3, 1),
(21, 14, 17, 1),
(22, 15, 2, 1);

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_pengembalian`
--

CREATE TABLE `detail_pengembalian` (
  `id_detail_pengembalian` int(11) NOT NULL,
  `id_pengembalian` int(11) NOT NULL,
  `id_peralatan` int(11) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `kondisi_kembali` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `detail_pengembalian`
--

INSERT INTO `detail_pengembalian` (`id_detail_pengembalian`, `id_pengembalian`, `id_peralatan`, `jumlah`, `kondisi_kembali`) VALUES
(1, 1, 1, 1, 'BAIK'),
(2, 1, 5, 1, 'BAIK'),
(3, 2, 2, 1, 'BAIK'),
(4, 3, 9, 1, 'BAIK'),
(5, 3, 13, 1, 'BAIK'),
(6, 4, 3, 1, 'BAIK'),
(7, 5, 6, 1, 'BAIK'),
(8, 5, 10, 1, 'BAIK'),
(9, 6, 11, 1, 'BAIK'),
(10, 7, 4, 1, 'BAIK'),
(11, 8, 7, 1, 'BAIK'),
(12, 8, 14, 1, 'BAIK'),
(13, 9, 12, 1, 'BAIK'),
(14, 10, 8, 1, 'BAIK'),
(15, 10, 15, 1, 'BAIK');

-- --------------------------------------------------------

--
-- Struktur dari tabel `kategori`
--

CREATE TABLE `kategori` (
  `id_kategori` int(11) NOT NULL,
  `nama_kategori` varchar(100) NOT NULL,
  `deskripsi` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `kategori`
--

INSERT INTO `kategori` (`id_kategori`, `nama_kategori`, `deskripsi`) VALUES
(1, 'Kamera DSLR', 'Kamera digital single lens reflex'),
(2, 'Kamera Mirrorless', 'Kamera digital tanpa mekanisme cermin'),
(3, 'Lensa Fix', 'Lensa dengan focal length tetap'),
(4, 'Lensa Zoom', 'Lensa dengan focal length variabel'),
(5, 'Tripod', 'Peralatan penyangga kamera'),
(6, 'Stabilizer', 'Peralatan penstabil kamera'),
(7, 'Lighting', 'Peralatan pencahayaan fotografi'),
(8, 'Audio', 'Peralatan perekaman suara'),
(9, 'Media Penyimpanan', 'Perangkat penyimpanan foto dan video'),
(10, 'Aksesoris Kamera', 'Peralatan penyimpanan dan perlindungan kamera');

-- --------------------------------------------------------

--
-- Struktur dari tabel `peminjaman`
--

CREATE TABLE `peminjaman` (
  `id_peminjaman` int(11) NOT NULL,
  `id_user` int(11) NOT NULL,
  `tanggal_pinjam` date NOT NULL,
  `tanggal_rencana_kembali` date NOT NULL,
  `status` enum('MENUNGGU','DISETUJUI','DITOLAK','DIKEMBALIKAN') DEFAULT 'MENUNGGU'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `peminjaman`
--

INSERT INTO `peminjaman` (`id_peminjaman`, `id_user`, `tanggal_pinjam`, `tanggal_rencana_kembali`, `status`) VALUES
(1, 2, '2026-11-01', '2026-11-03', 'DIKEMBALIKAN'),
(2, 3, '2026-11-05', '2026-11-07', 'DIKEMBALIKAN'),
(3, 4, '2026-11-08', '2026-11-10', 'DIKEMBALIKAN'),
(4, 2, '2026-11-12', '2026-11-14', 'DIKEMBALIKAN'),
(5, 3, '2026-11-15', '2026-11-17', 'DIKEMBALIKAN'),
(6, 4, '2026-11-18', '2026-11-20', 'DIKEMBALIKAN'),
(7, 2, '2026-11-21', '2026-11-23', 'DIKEMBALIKAN'),
(8, 3, '2026-11-24', '2026-11-26', 'DIKEMBALIKAN'),
(9, 4, '2026-11-27', '2026-11-29', 'DIKEMBALIKAN'),
(10, 2, '2026-11-29', '2026-12-01', 'DIKEMBALIKAN'),
(11, 3, '2026-12-05', '2026-12-10', 'DISETUJUI'),
(12, 4, '2026-12-08', '2026-12-12', 'MENUNGGU'),
(13, 2, '2026-12-06', '2026-12-09', 'DITOLAK'),
(14, 5, '2026-12-15', '2026-12-17', 'DITOLAK'),
(15, 5, '2026-12-15', '2026-12-17', 'DISETUJUI');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pengembalian`
--

CREATE TABLE `pengembalian` (
  `id_pengembalian` int(11) NOT NULL,
  `id_peminjaman` int(11) NOT NULL,
  `tanggal_kembali` date NOT NULL,
  `catatan` text DEFAULT NULL,
  `status_pengembalian` enum('MENUNGGU','DISETUJUI','DITOLAK') NOT NULL DEFAULT 'MENUNGGU'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `pengembalian`
--

INSERT INTO `pengembalian` (`id_pengembalian`, `id_peminjaman`, `tanggal_kembali`, `catatan`, `status_pengembalian`) VALUES
(1, 1, '2026-11-03', 'Barang dikembalikan dalam kondisi baik', 'DISETUJUI'),
(2, 2, '2026-11-07', 'Kamera dikembalikan sesuai jadwal', 'DISETUJUI'),
(3, 3, '2026-11-10', 'Seluruh perlengkapan lengkap', 'DISETUJUI'),
(4, 4, '2026-11-14', 'Kamera telah diperiksa', 'DISETUJUI'),
(5, 5, '2026-11-17', 'Peralatan dikembalikan dengan baik', 'DISETUJUI'),
(6, 6, '2026-11-20', 'Gimbal dikembalikan dalam kondisi baik', 'DISETUJUI'),
(7, 7, '2026-11-23', 'Kamera telah diperiksa dan lengkap', 'DISETUJUI'),
(8, 8, '2026-11-26', 'Peralatan dikembalikan sesuai jadwal', 'DISETUJUI'),
(9, 9, '2026-11-29', 'Stabilizer dikembalikan dengan baik', 'DISETUJUI'),
(10, 10, '2026-12-01', 'Seluruh peralatan dikembalikan lengkap', 'DISETUJUI');

-- --------------------------------------------------------

--
-- Struktur dari tabel `peralatan`
--

CREATE TABLE `peralatan` (
  `id_peralatan` int(11) NOT NULL,
  `id_kategori` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `jenis` varchar(50) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `kondisi` varchar(30) NOT NULL,
  `deskripsi` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `peralatan`
--

INSERT INTO `peralatan` (`id_peralatan`, `id_kategori`, `nama`, `jenis`, `stok`, `kondisi`, `deskripsi`) VALUES
(1, 1, 'Canon EOS 90D', 'KAMERA', 3, 'BAIK', 'Kamera DSLR untuk fotografi profesional'),
(2, 2, 'Sony A6400', 'KAMERA', 1, 'BAIK', 'Kamera mirrorless untuk fotografi dan videografi'),
(3, 2, 'Canon EOS R50', 'KAMERA', 2, 'BAIK', 'Kamera mirrorless untuk content creator'),
(4, 1, 'Nikon D7500', 'KAMERA', 3, 'BAIK', 'Kamera DSLR untuk kebutuhan fotografi'),
(5, 3, 'Canon EF 50mm f1.8', 'LENSA', 4, 'BAIK', 'Lensa fix untuk fotografi portrait'),
(6, 3, 'Sigma 30mm f1.4', 'LENSA', 3, 'BAIK', 'Lensa prime dengan aperture besar'),
(7, 4, 'Canon EF-S 18-55mm', 'LENSA', 4, 'BAIK', 'Lensa zoom standar untuk fotografi'),
(8, 4, 'Sony 16-50mm', 'LENSA', 3, 'BAIK', 'Lensa zoom standar kamera Sony'),
(9, 5, 'Tripod Takara ECO-193A', 'AKSESORIS', 5, 'BAIK', 'Tripod untuk stabilisasi kamera'),
(10, 5, 'Tripod Weifeng WF-6663A', 'AKSESORIS', 4, 'BAIK', 'Tripod untuk kamera DSLR dan mirrorless'),
(11, 6, 'DJI Ronin-SC', 'AKSESORIS', 2, 'BAIK', 'Gimbal stabilizer untuk kamera'),
(12, 6, 'Zhiyun Crane M2', 'AKSESORIS', 2, 'BAIK', 'Stabilizer kamera untuk videografi'),
(13, 7, 'Ring Light 18 Inch', 'AKSESORIS', 5, 'BAIK', 'Lampu ring untuk produksi konten'),
(14, 7, 'LED Video Light', 'AKSESORIS', 4, 'BAIK', 'Lampu LED untuk kebutuhan videografi'),
(15, 8, 'Microphone Wireless Boya', 'AKSESORIS', 5, 'BAIK', 'Mikrofon wireless untuk perekaman suara'),
(16, 8, 'Condenser Microphone', 'AKSESORIS', 2, 'BAIK', 'Mikrofon condenser untuk produksi audio'),
(17, 9, 'SanDisk Extreme 128GB', 'AKSESORIS', 8, 'BAIK', 'Kartu memori untuk penyimpanan foto dan video'),
(18, 9, 'Samsung EVO Plus 256GB', 'AKSESORIS', 5, 'BAIK', 'Kartu memori kapasitas besar'),
(19, 10, 'Camera Shoulder Bag', 'AKSESORIS', 5, 'BAIK', 'Tas kamera untuk penyimpanan peralatan'),
(20, 10, 'Camera Backpack', 'AKSESORIS', 4, 'BAIK', 'Tas kamera dengan kapasitas penyimpanan besar');

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','PEMINJAM') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id_user`, `nama`, `username`, `password`, `role`) VALUES
(1, 'Administrator CamSpace', 'admin', 'admin123', 'ADMIN'),
(2, 'Istiqomah Virginia', 'isty', 'isty123', 'PEMINJAM'),
(3, 'Rifdah Asyliyah', 'rifdah', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PEMINJAM'),
(4, 'Siti Ananda Rahma', 'rahma', 'rahma123', 'PEMINJAM'),
(5, 'Rifdah', 'ripuy', '$2a$10$qE1vQY.nvl6Pg4K/rDYAVuAo5RPBx4Lx2rqMU/dRNTCNWPJkYvIAO', 'PEMINJAM');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `detail_peminjaman`
--
ALTER TABLE `detail_peminjaman`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `id_peminjaman` (`id_peminjaman`),
  ADD KEY `id_peralatan` (`id_peralatan`);

--
-- Indeks untuk tabel `detail_pengembalian`
--
ALTER TABLE `detail_pengembalian`
  ADD PRIMARY KEY (`id_detail_pengembalian`),
  ADD KEY `id_pengembalian` (`id_pengembalian`),
  ADD KEY `id_peralatan` (`id_peralatan`);

--
-- Indeks untuk tabel `kategori`
--
ALTER TABLE `kategori`
  ADD PRIMARY KEY (`id_kategori`);

--
-- Indeks untuk tabel `peminjaman`
--
ALTER TABLE `peminjaman`
  ADD PRIMARY KEY (`id_peminjaman`),
  ADD KEY `id_user` (`id_user`);

--
-- Indeks untuk tabel `pengembalian`
--
ALTER TABLE `pengembalian`
  ADD PRIMARY KEY (`id_pengembalian`),
  ADD UNIQUE KEY `id_peminjaman` (`id_peminjaman`);

--
-- Indeks untuk tabel `peralatan`
--
ALTER TABLE `peralatan`
  ADD PRIMARY KEY (`id_peralatan`),
  ADD KEY `id_kategori` (`id_kategori`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `detail_peminjaman`
--
ALTER TABLE `detail_peminjaman`
  MODIFY `id_detail` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT untuk tabel `detail_pengembalian`
--
ALTER TABLE `detail_pengembalian`
  MODIFY `id_detail_pengembalian` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT untuk tabel `kategori`
--
ALTER TABLE `kategori`
  MODIFY `id_kategori` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT untuk tabel `peminjaman`
--
ALTER TABLE `peminjaman`
  MODIFY `id_peminjaman` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT untuk tabel `pengembalian`
--
ALTER TABLE `pengembalian`
  MODIFY `id_pengembalian` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT untuk tabel `peralatan`
--
ALTER TABLE `peralatan`
  MODIFY `id_peralatan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=21;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `detail_peminjaman`
--
ALTER TABLE `detail_peminjaman`
  ADD CONSTRAINT `detail_peminjaman_ibfk_1` FOREIGN KEY (`id_peminjaman`) REFERENCES `peminjaman` (`id_peminjaman`),
  ADD CONSTRAINT `detail_peminjaman_ibfk_2` FOREIGN KEY (`id_peralatan`) REFERENCES `peralatan` (`id_peralatan`);

--
-- Ketidakleluasaan untuk tabel `detail_pengembalian`
--
ALTER TABLE `detail_pengembalian`
  ADD CONSTRAINT `detail_pengembalian_ibfk_1` FOREIGN KEY (`id_pengembalian`) REFERENCES `pengembalian` (`id_pengembalian`),
  ADD CONSTRAINT `detail_pengembalian_ibfk_2` FOREIGN KEY (`id_peralatan`) REFERENCES `peralatan` (`id_peralatan`);

--
-- Ketidakleluasaan untuk tabel `peminjaman`
--
ALTER TABLE `peminjaman`
  ADD CONSTRAINT `peminjaman_ibfk_1` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`);

--
-- Ketidakleluasaan untuk tabel `pengembalian`
--
ALTER TABLE `pengembalian`
  ADD CONSTRAINT `pengembalian_ibfk_1` FOREIGN KEY (`id_peminjaman`) REFERENCES `peminjaman` (`id_peminjaman`);

--
-- Ketidakleluasaan untuk tabel `peralatan`
--
ALTER TABLE `peralatan`
  ADD CONSTRAINT `peralatan_ibfk_1` FOREIGN KEY (`id_kategori`) REFERENCES `kategori` (`id_kategori`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
