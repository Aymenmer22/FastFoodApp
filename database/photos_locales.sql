-- =====================================================
-- FastFood App - Utiliser les photos integrees a l'application (option C)
-- Supprime les liens internet (loremflickr) mis par photos_produits.sql.
-- Les produits sans image_url affichent l'image integree a l'APK.
-- Les photos envoyees par l'admin (Firebase Storage) sont conservees.
-- =====================================================
USE fastfood_db;
UPDATE produit   SET image_url = NULL WHERE image_url LIKE '%loremflickr%';
UPDATE categorie SET image_url = NULL WHERE image_url LIKE '%loremflickr%';
SELECT nom_produit, image_url FROM produit;
