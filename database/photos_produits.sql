-- =====================================================
-- FastFood App - PHOTOS des produits et categories (URL)
-- A lancer apres fastfood_db.sql. Peut etre relance sans risque.
-- Les images sont chargees depuis internet (loremflickr.com) :
-- le telephone doit avoir acces a internet.
-- Pour mettre vos propres photos : UPDATE produit SET image_url='https://...' WHERE nom_produit='...';
-- =====================================================
USE fastfood_db;

UPDATE produit SET image_url='https://loremflickr.com/600/400/hamburger?lock=1' WHERE nom_produit='Classic Burger';
UPDATE produit SET image_url='https://loremflickr.com/600/400/cheeseburger?lock=2' WHERE nom_produit='Cheese Burger';
UPDATE produit SET image_url='https://loremflickr.com/600/400/burger,beef?lock=3' WHERE nom_produit='Double Burger';
UPDATE produit SET image_url='https://loremflickr.com/600/400/chicken,burger?lock=4' WHERE nom_produit='Chicken Burger';
UPDATE produit SET image_url='https://loremflickr.com/600/400/pizza,margherita?lock=5' WHERE nom_produit='Pizza Margherita';
UPDATE produit SET image_url='https://loremflickr.com/600/400/pizza,ham?lock=6' WHERE nom_produit='Pizza Reine';
UPDATE produit SET image_url='https://loremflickr.com/600/400/pizza,cheese?lock=7' WHERE nom_produit='Pizza 4 Fromages';
UPDATE produit SET image_url='https://loremflickr.com/600/400/chicken,sandwich?lock=8' WHERE nom_produit='Sandwich Poulet';
UPDATE produit SET image_url='https://loremflickr.com/600/400/tuna,sandwich?lock=9' WHERE nom_produit='Sandwich Thon';
UPDATE produit SET image_url='https://loremflickr.com/600/400/panini?lock=10' WHERE nom_produit='Panini Viande';
UPDATE produit SET image_url='https://loremflickr.com/600/400/tacos?lock=11' WHERE nom_produit='Tacos Classique';
UPDATE produit SET image_url='https://loremflickr.com/600/400/tacos,meat?lock=12' WHERE nom_produit='Tacos Mixte';
UPDATE produit SET image_url='https://loremflickr.com/600/400/wrap,chicken?lock=13' WHERE nom_produit='Wrap Poulet';
UPDATE produit SET image_url='https://loremflickr.com/600/400/cola,can?lock=14' WHERE nom_produit='Coca-Cola 33cl';
UPDATE produit SET image_url='https://loremflickr.com/600/400/orange,juice?lock=15' WHERE nom_produit='Jus d''Orange';
UPDATE produit SET image_url='https://loremflickr.com/600/400/water,bottle?lock=16' WHERE nom_produit='Eau Minerale 50cl';
UPDATE produit SET image_url='https://loremflickr.com/600/400/espresso,coffee?lock=17' WHERE nom_produit='Cafe';

UPDATE categorie SET image_url='https://loremflickr.com/600/400/hamburger?lock=20' WHERE nom_categorie='Hamburgers';
UPDATE categorie SET image_url='https://loremflickr.com/600/400/pizza?lock=21' WHERE nom_categorie='Pizzas';
UPDATE categorie SET image_url='https://loremflickr.com/600/400/sandwich?lock=22' WHERE nom_categorie='Sandwichs';
UPDATE categorie SET image_url='https://loremflickr.com/600/400/tacos?lock=23' WHERE nom_categorie='Tacos';
UPDATE categorie SET image_url='https://loremflickr.com/600/400/drink?lock=24' WHERE nom_categorie='Boissons';

SELECT nom_produit, image_url FROM produit;
