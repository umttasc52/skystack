-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jun 12, 2025 at 02:48 PM
-- Server version: 10.4.28-MariaDB
-- PHP Version: 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `rewardapp`
--

-- --------------------------------------------------------

--
-- Table structure for table `account_delete_request`
--

CREATE TABLE `account_delete_request` (
  `id` int(11) NOT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `status` int(10) NOT NULL DEFAULT 0,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `admin_setting`
--

CREATE TABLE `admin_setting` (
  `id` int(11) NOT NULL,
  `api_key` varchar(255) DEFAULT NULL,
  `offer_secret_key` varchar(255) DEFAULT NULL,
  `cpx_postback` varchar(255) DEFAULT NULL,
  `onesignal_appid` varchar(255) DEFAULT NULL,
  `onesignal_restapi` varchar(255) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `admin_setting`
--

INSERT INTO `admin_setting` (`id`, `api_key`, `offer_secret_key`, `cpx_postback`, `onesignal_appid`, `onesignal_restapi`) VALUES
(1, '0NtCe2obYa13c3Bc1UEbVVj4p8IEDW', 'AA6svHIHUlMDj8w', 'status={status}&trans_id={trans_id}&user_id={user_id}&amount_local={amount_local}&amount_usd={amount_usd}&offer_id={offer_ID}&ip_click={ip_click}\n', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `ad_network`
--

CREATE TABLE `ad_network` (
  `id` int(11) NOT NULL,
  `ad_id` tinyint(3) DEFAULT NULL,
  `slug` varchar(50) DEFAULT NULL,
  `title` varchar(100) DEFAULT NULL,
  `app_id` varchar(255) DEFAULT NULL,
  `banner_id` varchar(255) DEFAULT NULL,
  `inter_id` varchar(255) DEFAULT NULL,
  `native_id` varchar(255) DEFAULT NULL,
  `reward_id` varchar(255) DEFAULT NULL,
  `def_ad` tinyint(1) NOT NULL DEFAULT 0,
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `tag` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ad_network`
--

INSERT INTO `ad_network` (`id`, `ad_id`, `slug`, `title`, `app_id`, `banner_id`, `inter_id`, `native_id`, `reward_id`, `def_ad`, `status`, `tag`) VALUES
(1, 1, 'admob', 'Google Admob', 'ca-app-pub-3940256099942544~3347511713', 'ca-app-pub-3940256099942544/9214589741', 'ca-app-pub-3940256099942544/1033173712', 'ca-app-pub-3940256099942544/2247696110', 'ca-app-pub-3940256099942544/5224354917', 0, 1, 'b,i,n,r'),
(2, 2, 'adx', 'Google Adx', 'ca-app-pub-3940256099942544~3347511713', '/21775744923/example/adaptive-banner', '/21775744923/example/interstitial', '/21775744923/example/native', '/21775744923/example/rewarded', 0, 1, 'b,i,n,r'),
(3, 3, 'unity', 'Unity Ad', '3774315', NULL, 'Android_Interstitial', NULL, 'Android_Rewarded', 0, 1, 'i,r'),
(4, 4, 'levelplay', 'Unity Level Play[Ironsource]', NULL, NULL, NULL, NULL, NULL, 0, 0, 'b,i,r'),
(5, 5, 'applovin', 'Applovin', NULL, NULL, NULL, NULL, NULL, 0, 0, 'b,i,n,r'),
(6, 6, 'inmobi', 'Inmobi', NULL, NULL, NULL, NULL, NULL, 0, 0, 'b,i,r'),
(7, 7, 'vungle', 'Vungle', '628480002ef4ac826dda23ad', NULL, 'INTER-5210965', NULL, 'DEFAULT-0765365', 0, 1, 'b,i,r'),
(8, 8, 'fb', 'Facebook AD', NULL, NULL, NULL, NULL, NULL, 0, 0, 'b,i,n,r');

-- --------------------------------------------------------

--
-- Table structure for table `appsname`
--

CREATE TABLE `appsname` (
  `id` int(11) NOT NULL,
  `app_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image` varchar(255) NOT NULL,
  `points` varchar(255) NOT NULL,
  `views` int(11) NOT NULL DEFAULT 0,
  `url` varchar(255) NOT NULL,
  `appurl` varchar(255) NOT NULL,
  `details` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `status` int(11) DEFAULT 0,
  `inserted_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `app_setting`
--

CREATE TABLE `app_setting` (
  `id` int(11) NOT NULL,
  `spinlimit` varchar(255) NOT NULL,
  `scratch_limit` int(11) NOT NULL DEFAULT 10,
  `scratch_coin` varchar(255) NOT NULL DEFAULT '10,30',
  `referral_points` varchar(255) NOT NULL,
  `rewardvideo_point` varchar(255) NOT NULL,
  `dailycheckin_point` varchar(10) NOT NULL,
  `firebase_key` varchar(255) NOT NULL,
  `bonus` varchar(255) DEFAULT NULL,
  `one_device` varchar(255) NOT NULL DEFAULT 'true',
  `one_ip` varchar(255) NOT NULL DEFAULT '3',
  `isVpn` varchar(255) DEFAULT 'false',
  `game_coin` varchar(255) NOT NULL DEFAULT '5'
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `app_setting`
--

INSERT INTO `app_setting` (`id`, `spinlimit`, `scratch_limit`, `scratch_coin`, `referral_points`, `rewardvideo_point`, `dailycheckin_point`, `firebase_key`, `bonus`, `one_device`, `one_ip`, `isVpn`, `game_coin`) VALUES
(1, '30', 10, '10,30', '100', '15', '20', 'Hhhhbb', '500', 'false', '3', 'true', '5');

-- --------------------------------------------------------

--
-- Table structure for table `customer`
--

CREATE TABLE `customer` (
  `cust_id` int(11) NOT NULL,
  `uid` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `token` varchar(255) NOT NULL,
  `ip` varchar(255) DEFAULT NULL,
  `refferal_id` varchar(255) DEFAULT NULL,
  `from_refer` int(11) NOT NULL DEFAULT 0,
  `email` varchar(255) NOT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `type` varchar(255) NOT NULL DEFAULT 'email',
  `profile` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `balance` varchar(255) NOT NULL DEFAULT '0',
  `status` int(11) NOT NULL DEFAULT 0,
  `spn` int(11) NOT NULL DEFAULT 0,
  `dcheck` varchar(255) DEFAULT NULL,
  `web` int(11) DEFAULT 0,
  `td` varchar(255) NOT NULL DEFAULT '2022-17-08',
  `math` int(11) NOT NULL DEFAULT 0,
  `video` int(11) NOT NULL DEFAULT 0,
  `scratch` int(11) NOT NULL DEFAULT 0,
  `banned_time` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `emailVerified` varchar(255) DEFAULT 'false',
  `inserted_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `customer`
--

-- --------------------------------------------------------

--
-- Table structure for table `daily_points`
--

CREATE TABLE `daily_points` (
  `id` int(11) NOT NULL,
  `cust_id` int(11) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp()
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `employees`
--

CREATE TABLE `employees` (
  `id` int(11) NOT NULL,
  `name` varchar(150) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `password` varchar(250) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `role_edit` varchar(255) NOT NULL DEFAULT 'false',
  `role_create` varchar(255) NOT NULL DEFAULT 'false',
  `role_delete` varchar(255) NOT NULL DEFAULT 'false',
  `role_user` varchar(255) NOT NULL DEFAULT 'false',
  `role_setting` varchar(255) NOT NULL DEFAULT 'false',
  `licence` varchar(255) DEFAULT NULL,
  `package` varchar(255) DEFAULT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `employees`
--

INSERT INTO `employees` (`id`, `name`, `email`, `password`, `created_at`, `updated_at`, `status`, `role_edit`, `role_create`, `role_delete`, `role_user`, `role_setting`, `licence`, `package`) VALUES
(3, 'sumer', 'admin@gmail.com', '$2y$10$kfNf0kHBT0NbQr5RSu..TevofErcH0OH7kuEQPioOdzy0aNq.bmsa', '2021-03-18 04:03:03', '2024-08-05 10:58:01', NULL, 'true', 'true', 'true', 'true', 'true', 'Njc1ODE4MTU=', 'Y29tLmFwcC5yZXdhcmRhcHA=');

-- --------------------------------------------------------

--
-- Table structure for table `feedback`
--

CREATE TABLE `feedback` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `feedback` varchar(255) NOT NULL,
  `inserted_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `frontend`
--

CREATE TABLE `frontend` (
  `id` int(15) NOT NULL,
  `logo` varchar(255) DEFAULT NULL,
  `favicon` varchar(100) DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `top_image` varchar(255) DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image1` varchar(255) DEFAULT NULL,
  `short_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `short_subtitle` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `slide_image1` varchar(255) DEFAULT NULL,
  `slide_title1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `slide_desc1` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `slide_image2` varchar(255) DEFAULT NULL,
  `slide_title2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `slide_desc2` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `slide_image3` varchar(255) DEFAULT NULL,
  `slide_title3` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `slide_desc3` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `download_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `download_type` int(10) NOT NULL DEFAULT 0 COMMENT '0=player\\1=manual',
  `download_link` varchar(255) DEFAULT NULL,
  `download_file` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `frontend`
--

INSERT INTO `frontend` (`id`, `logo`, `favicon`, `title`, `top_image`, `description`, `image1`, `short_title`, `short_subtitle`, `slide_image1`, `slide_title1`, `slide_desc1`, `slide_image2`, `slide_title2`, `slide_desc2`, `slide_image3`, `slide_title3`, `slide_desc3`, `download_title`, `download_type`, `download_link`, `download_file`) VALUES
(1, NULL, NULL, 'Reward App', '6758213c97b31.jpg', 'Welcome to Reward app here you can earn money by simple tasks. manage your all task history in app. and redeem your coins in multiple type gift card like Amazon,Paypal,Google Play Gift. also you can reddem in multiple Game currency', NULL, 'Why Reward App', 'Let\'s Explore Some Feature of Reward App', '6758242e6636f.png', 'Offers , Surveys', 'complete offers, Surveys and earn unlimited there is no limit. manage your all earning in history section. so you can easily check from where you earned.', '675824f1431d5.png', 'Play Games, Refer Earn', 'Play daily games and earn coins. also invite your friend you will get invite bonus when your friend submit his first redeems', '6758237b54ee9.png', 'Redeem Coin', 'Available multiple category of Rewards, choose which one best for you. after redeem you will get amount in few hours', 'Download App', 1, NULL, 'Reward-App.apk');

-- --------------------------------------------------------

--
-- Table structure for table `games`
--

CREATE TABLE `games` (
  `id` int(11) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `link` varchar(255) DEFAULT NULL,
  `time` varchar(255) DEFAULT '1',
  `browser_type` varchar(255) NOT NULL DEFAULT '0' COMMENT '0 = inapp / 1= custom tab',
  `orientation` int(10) NOT NULL DEFAULT 0 COMMENT '0= portrait / 1= landscape',
  `coin` varchar(255) DEFAULT '10',
  `played_user` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

-- --------------------------------------------------------

--
-- Table structure for table `global_msg`
--

CREATE TABLE `global_msg` (
  `id` int(11) NOT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `type` int(20) NOT NULL DEFAULT 0 COMMENT '0=success/1=faild',
  `image` varchar(255) DEFAULT NULL,
  `dismiss` int(10) DEFAULT 0 COMMENT '0=yes/1=no',
  `status` int(10) NOT NULL DEFAULT 0 COMMENT '0=not read/1=read',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `home_banner`
--

CREATE TABLE `home_banner` (
  `id` int(11) NOT NULL,
  `banner` varchar(255) DEFAULT NULL,
  `link` varchar(255) DEFAULT NULL,
  `bannertype` varchar(255) DEFAULT NULL,
  `onclick` varchar(255) DEFAULT NULL,
  `status` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `hotoffer_data`
--

CREATE TABLE `hotoffer_data` (
  `id` int(11) NOT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `task_id` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `status` int(10) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `hot_offer`
--

CREATE TABLE `hot_offer` (
  `id` int(11) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `coin` int(11) NOT NULL,
  `url` varchar(255) DEFAULT NULL,
  `task_limit` int(20) NOT NULL DEFAULT 50,
  `views` int(20) NOT NULL DEFAULT 0,
  `status` int(10) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `lang`
--

CREATE TABLE `lang` (
  `id` int(11) NOT NULL,
  `code` varchar(255) DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `status` int(10) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `lang`
--

INSERT INTO `lang` (`id`, `code`, `title`, `image`, `status`) VALUES
(1, 'en', 'English', 'icusa_1705496076.png', 0),
(3, 'es', 'Spanish', 'spain_1705496170.png', 0),
(4, 'tr', 'Turkey', 'icturkey_1705496123.png', 0),
(5, 'ar', 'Arabic', '1200pxFlagoftheArabiclanguagesvg_1719912685.png', 0);

-- --------------------------------------------------------

--
-- Table structure for table `lang_text`
--

CREATE TABLE `lang_text` (
  `id` int(11) NOT NULL,
  `lang` varchar(255) NOT NULL DEFAULT 'en',
  `txt_key` varchar(255) CHARACTER SET utf8 COLLATE utf8_bin DEFAULT NULL,
  `txt_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `lang_text`
--

INSERT INTO `lang_text` (`id`, `lang`, `txt_key`, `txt_value`, `type`) VALUES
(659, 'en', 'something_went_wrong', 'Something Went wrong.', 'server'),
(660, 'en', 'incorrect_password', 'Incorrent Password.', 'server'),
(661, 'en', 'email_not_found', 'Email Not Found.', 'server'),
(662, 'en', 'account_already_exist', 'Account Already Exist!', 'server'),
(663, 'en', 'account_already_exist_with', 'Account Already Exist with', 'server'),
(664, 'en', 'username_taken', 'Username has already taken !', 'server'),
(665, 'en', 'email_taken', 'Email has already taken !', 'server'),
(666, 'en', 'phone_taken', 'Phone Number has already taken !', 'server'),
(667, 'en', 'account_create_error', 'Error while create account!', 'server'),
(668, 'en', 'account_belong_to_other_login', 'Oops the account belong to normal email password.', 'server'),
(669, 'en', 'account_connected_with_google', 'Account Connected with google account please login using google', 'server'),
(670, 'en', 'otp_sent_to_mail', 'Otp Sended To Your Mail', 'server'),
(671, 'en', 'password_update_login_now', 'Password Updated Successfully Login Now', 'server'),
(672, 'en', 'error_to_update_pass', 'Error to Update Password', 'server'),
(673, 'en', 'profile_update_success', 'Profile Update successfully.', 'server'),
(674, 'en', 'password_update_succes', 'Password Update successfully.', 'server'),
(675, 'en', 'email_has_been_sent_check_inbox', 'Email has been sent. Please check your mail and also spam folder !!', 'server'),
(676, 'en', 'cant_use_self_refer', 'You Cant Use your own refer code!!', 'server'),
(677, 'en', 'coin_credit_from', 'Coin Credit From', 'server'),
(678, 'en', 'bonus_claim_success', 'Bonus Claimed Successfully!!', 'server'),
(679, 'en', 'bonus_already_claimed', 'Bonus Already Claimed!!', 'server'),
(680, 'en', 'bonus_received', 'Bonus Received', 'server'),
(681, 'en', 'today_daily_bonus_already_claimed', 'Today Daily Bonus Already Claimed', 'server'),
(682, 'en', 'today_task_limit_completed', 'Today Task Limit Completed', 'server'),
(683, 'en', 'today_no_task_left', 'Today No Task Left', 'server'),
(684, 'en', 'game_point_already_claimed', 'This Game Point Already Claimed Today', 'server'),
(685, 'en', 'redeem_successfully', 'Redeem Successfully !', 'server'),
(686, 'en', 'not_enough_coin', 'Not Enough Coin!!', 'server'),
(687, 'en', 'data_not_found', 'data not found!!', 'server'),
(688, 'en', 'enter_valid_refer_code', 'Please Enter Valid Refer Code!!', 'server'),
(689, 'en', 'old_password_not_correct', 'Old password is not correct.', 'server'),
(690, 'en', 'daily_bonus_remark', 'Daily checkin Bonus', 'server'),
(691, 'en', 'spin_bonus_remark', 'Lucky Spin Bonus', 'server'),
(692, 'en', 'scratch_bonus_remark', 'Scratch Card Bonus', 'server'),
(693, 'en', 'video_bonus_remark', 'Video Tutorial Watched', 'server'),
(694, 'en', 'article_bonus_remark', 'Article Read Bonus', 'server'),
(695, 'en', 'offer_bonus_remark', 'Offers Completed Bonus', 'server'),
(696, 'en', 'redeem_remark', 'Coin Withdrawal!!', 'server'),
(697, 'en', 'game_remark', 'Game Bonus!', 'server'),
(698, 'en', 'quiz_remark', 'Math Quiz Bonus!', 'server'),
(739, 'es', 'something_went_wrong', 'Algo salió mal.', 'server'),
(740, 'es', 'incorrect_password', 'Incorrect Password.', 'server'),
(741, 'es', 'email_not_found', 'El correo electrónico no encontrado.', 'server'),
(742, 'es', 'account_already_exist', '¡La cuenta ya existe!', 'server'),
(743, 'es', 'account_already_exist_with', 'La cuenta ya existe con', 'server'),
(744, 'es', 'username_taken', '¡El nombre de usuario ya está en uso!', 'server'),
(745, 'es', 'email_taken', '¡El correo electrónico ya ha sido recibido!', 'server'),
(746, 'es', 'phone_taken', '¡El número de teléfono ya ha sido ocupado!', 'server'),
(747, 'es', 'account_create_error', '¡Error al crear la cuenta!', 'server'),
(748, 'es', 'account_belong_to_other_login', 'Vaya, la cuenta pertenece a la contraseña de correo electrónico normal.', 'server'),
(749, 'es', 'account_connected_with_google', 'Cuenta conectada con una cuenta de Google. Inicie sesión con Google.', 'server'),
(750, 'es', 'otp_sent_to_mail', 'Otp Enviar a tu correo', 'server'),
(751, 'es', 'password_update_login_now', 'Contraseña actualizada exitosamente Inicie sesión ahora', 'server'),
(752, 'es', 'error_to_update_pass', 'Error al actualizar la contraseña', 'server'),
(753, 'es', 'profile_update_success', 'Actualización de perfil exitosa.', 'server'),
(754, 'es', 'password_update_succes', 'Actualización de contraseña exitosa.', 'server'),
(755, 'es', 'email_has_been_sent_check_inbox', 'E-mail ha sido enviado. ¡¡Por favor revisa tu correo y también la carpeta de spam!!', 'server'),
(756, 'es', 'cant_use_self_refer', '¡¡No puedes usar tu propio código de referencia!!', 'server'),
(757, 'es', 'coin_credit_from', 'Crédito de monedas desde', 'server'),
(758, 'es', 'bonus_claim_success', '¡¡Bono reclamado con éxito!!', 'server'),
(759, 'es', 'bonus_already_claimed', 'Límite de tareas de hoy completado', 'server'),
(760, 'es', 'bonus_received', 'Bonificación recibida', 'server'),
(761, 'es', 'today_daily_bonus_already_claimed', 'Bono diario de hoy ya reclamado', 'server'),
(762, 'es', 'today_task_limit_completed', 'hahggggggggggggggg', 'server'),
(763, 'es', 'today_no_task_left', 'Hoy no queda ninguna tarea', 'server'),
(764, 'es', 'game_point_already_claimed', 'Este punto de juego ya se ha reclamado hoy', 'server'),
(765, 'es', 'redeem_successfully', '¡Canjee con éxito!', 'server'),
(766, 'es', 'not_enough_coin', '¡¡No hay suficientes monedas!!', 'server'),
(767, 'es', 'data_not_found', '¡¡Datos no encontrados!!', 'server'),
(768, 'es', 'enter_valid_refer_code', '¡Ingrese un código de referencia válido!', 'server'),
(769, 'es', 'old_password_not_correct', 'La contraseña anterior no es correcta.', 'server'),
(770, 'es', 'daily_bonus_remark', 'Bonificación por check-in diario', 'server'),
(771, 'es', 'spin_bonus_remark', 'Bono de giro de la suerte', 'server'),
(772, 'es', 'scratch_bonus_remark', 'Bono de tarjeta rasca y gana', 'server'),
(773, 'es', 'video_bonus_remark', 'Vídeo tutorial visto', 'server'),
(774, 'es', 'article_bonus_remark', 'Bono de lectura de artículo', 'server'),
(775, 'es', 'offer_bonus_remark', 'Ofertas de bonificación completadas', 'server'),
(776, 'es', 'redeem_remark', 'Retiro de monedas!!', 'server'),
(777, 'es', 'game_remark', '¡Bono de juego!', 'server'),
(778, 'es', 'quiz_remark', '¡Bono de prueba de matemáticas!', 'server'),
(779, 'tr', 'something_went_wrong', 'Bir şeyler yanlış gitti.', 'server'),
(780, 'tr', 'incorrect_password', 'Yanlış parola.', 'server'),
(781, 'tr', 'email_not_found', 'Email bulunamadı.', 'server'),
(782, 'tr', 'account_already_exist', 'Hesap Zaten Mevcut!', 'server'),
(783, 'tr', 'account_already_exist_with', 'Hesap Zaten Mevcut', 'server'),
(784, 'tr', 'username_taken', 'Kullanıcı adı zaten alınmış!', 'server'),
(785, 'tr', 'email_taken', 'E-posta zaten alınmış!', 'server'),
(786, 'tr', 'phone_taken', 'Telefon Numarası zaten alınmış!', 'server'),
(787, 'tr', 'account_create_error', 'Hesap oluştururken hata oluştu!', 'server'),
(788, 'tr', 'account_belong_to_other_login', 'Hata! Hesap normal e-posta şifresine ait.', 'server'),
(789, 'tr', 'account_connected_with_google', 'Hesap Google hesabına bağlı lütfen google\'ı kullanarak giriş yapın', 'server'),
(790, 'tr', 'otp_sent_to_mail', 'Otp Postanıza Gönderildi', 'server'),
(791, 'tr', 'password_update_login_now', 'Şifre Başarıyla Güncellendi Şimdi Giriş Yapın', 'server'),
(792, 'tr', 'error_to_update_pass', 'Şifre Güncelleme Hatası', 'server'),
(793, 'tr', 'profile_update_success', 'Profil Güncelleme başarıyla tamamlandı.', 'server'),
(794, 'tr', 'password_update_succes', 'Şifre Güncelleme başarıyla tamamlandı.', 'server'),
(795, 'tr', 'email_has_been_sent_check_inbox', 'Mail gönderildi. Lütfen e-postanızı ve spam klasörünüzü de kontrol edin!!', 'server'),
(796, 'tr', 'cant_use_self_refer', 'Kendi referans kodunuzu kullanamazsınız!!', 'server'),
(797, 'tr', 'coin_credit_from', 'Koin Kredisi', 'server'),
(798, 'tr', 'bonus_claim_success', 'Bonus Başarıyla Alındı!!', 'server'),
(799, 'tr', 'bonus_already_claimed', 'Bonus Zaten Talep Edildi!!', 'server'),
(800, 'tr', 'bonus_received', 'Alınan Bonus', 'server'),
(801, 'tr', 'today_daily_bonus_already_claimed', 'Bugünün Günlük Bonusu Zaten Talep Edildi', 'server'),
(802, 'tr', 'today_task_limit_completed', 'Bugün Görev Limiti Tamamlandı', 'server'),
(803, 'tr', 'today_no_task_left', 'Bugün Hiçbir Görev Kalmadı', 'server'),
(804, 'tr', 'game_point_already_claimed', 'Bu Oyun Noktası Bugün Zaten Hak Kazandı', 'server'),
(805, 'tr', 'redeem_successfully', 'Başarıyla Kullanın!', 'server'),
(806, 'tr', 'not_enough_coin', 'Yeterli Para Yok!!', 'server'),
(807, 'tr', 'data_not_found', 'veri bulunamadı!!', 'server'),
(808, 'tr', 'enter_valid_refer_code', 'Lütfen Geçerli Başvuru Kodunu Girin!!', 'server'),
(809, 'tr', 'old_password_not_correct', 'Eski şifre doğru değil.', 'server'),
(810, 'tr', 'daily_bonus_remark', 'Günlük check-in Bonusu', 'server'),
(811, 'tr', 'spin_bonus_remark', 'Şanslı Döndürme Bonusu', 'server'),
(812, 'tr', 'scratch_bonus_remark', 'Kazı Kazan Bonusu', 'server'),
(813, 'tr', 'video_bonus_remark', 'Video Eğitimi İzlendi', 'server'),
(814, 'tr', 'article_bonus_remark', 'Makale Okuma Bonusu', 'server'),
(815, 'tr', 'offer_bonus_remark', 'Tamamlanan Bonus Teklifleri', 'server'),
(816, 'tr', 'redeem_remark', 'Para Çekme!!', 'server'),
(817, 'tr', 'game_remark', 'Oyun Açıklama Bonusu', 'server'),
(818, 'tr', 'quiz_remark', 'Matematik Sınavı Bonusu!', 'server'),
(819, 'en', 'offer_Already_Submited', 'Offer Already Submitted', 'server'),
(821, 'es', 'offer_Already_Submited', 'Oferta ya enviada', 'server'),
(822, 'tr', 'offer_Already_Submited', 'Teklif Zaten Gönderildi', 'server'),
(823, 'en', 'Oops_you_are_late_offer_limit_has_been_completed', 'Oops you are late Offer limit has been completed', 'server'),
(825, 'es', 'Oops_you_are_late_offer_limit_has_been_completed', 'Vaya, llegas tarde. El límite de la oferta se ha completado.', 'server'),
(826, 'tr', 'Oops_you_are_late_offer_limit_has_been_completed', 'Hata! Geç kaldınız Teklif limiti tamamlandı', 'server'),
(827, 'en', 'Offer_Submit_Successfully_Bonus_will_be_receive_after_verification', 'Offer Submit Successfully Bonus will be receive after verification', 'server'),
(829, 'es', 'Offer_Submit_Successfully_Bonus_will_be_receive_after_verification', 'La oferta se envió correctamente. La bonificación se recibirá después de la verificación.', 'server'),
(830, 'tr', 'Offer_Submit_Successfully_Bonus_will_be_receive_after_verification', 'Teklif Başarıyla Gönderildi Bonus, doğrulamanın ardından alınacak', 'server'),
(831, 'en', 'hot_offer_approved', 'Your Offer has been approved and coin are credited', 'server'),
(832, 'ar', 'something_went_wrong', 'هناك خطأ ما.', 'server'),
(833, 'ar', 'incorrect_password', 'كلمة السر الحالية.', 'server'),
(834, 'ar', 'email_not_found', 'البريد الإلكتروني غير موجود.', 'server'),
(835, 'ar', 'account_already_exist', 'الحساب موجود مسبقا!', 'server'),
(836, 'ar', 'account_already_exist_with', 'الحساب موجود بالفعل مع', 'server'),
(837, 'ar', 'username_taken', 'لقد تم أخذ اسم المستخدم بالفعل!', 'server'),
(838, 'ar', 'email_taken', 'البريد الإلكتروني اتخذت بالفعل !', 'server'),
(839, 'ar', 'phone_taken', 'لقد تم أخذ رقم الهاتف بالفعل!', 'server'),
(840, 'ar', 'account_create_error', 'حدث خطأ أثناء إنشاء الحساب!', 'server'),
(841, 'ar', 'account_belong_to_other_login', 'عفوًا، الحساب ينتمي إلى كلمة مرور البريد الإلكتروني العادية.', 'server'),
(842, 'ar', 'account_connected_with_google', 'الحساب متصل بحساب جوجل يرجى تسجيل الدخول باستخدام جوجل', 'server'),
(843, 'ar', 'otp_sent_to_mail', 'تم إرسال Otp إلى بريدك', 'server'),
(844, 'ar', 'password_update_login_now', 'تم تحديث كلمة المرور بنجاح قم بتسجيل الدخول الآن', 'server'),
(845, 'ar', 'error_to_update_pass', 'خطأ في تحديث كلمة المرور', 'server'),
(846, 'ar', 'profile_update_success', 'تم تحديث الملف الشخصي بنجاح.', 'server'),
(847, 'ar', 'password_update_succes', 'تم تحديث كلمة المرور بنجاح.', 'server'),
(848, 'ar', 'email_has_been_sent_check_inbox', 'تم ارسال البريد الالكتروني. يرجى التحقق من البريد الخاص بك وأيضا مجلد البريد العشوائي !!', 'server'),
(849, 'ar', 'cant_use_self_refer', 'لا يمكنك استخدام رمز الإحالة الخاص بك!!', 'server'),
(850, 'ar', 'coin_credit_from', 'عملة الائتمان من ', 'server'),
(851, 'ar', 'bonus_claim_success', 'تم المطالبة بالمكافأة بنجاح!!', 'server'),
(852, 'ar', 'bonus_already_claimed', 'المكافأة تمت المطالبة بها بالفعل!!', 'server'),
(853, 'ar', 'bonus_received', 'تم استلام المكافأة', 'server'),
(854, 'ar', 'today_daily_bonus_already_claimed', 'اليوم تمت المطالبة بالمكافأة اليومية بالفعل', 'server'),
(855, 'ar', 'today_task_limit_completed', 'تم الانتهاء من حد المهمة اليوم', 'server'),
(856, 'ar', 'today_no_task_left', 'اليوم لم يتبق أي مهمة', 'server'),
(857, 'ar', 'game_point_already_claimed', 'تمت المطالبة بنقطة اللعبة هذه بالفعل اليوم', 'server'),
(858, 'ar', 'redeem_successfully', 'تم الاسترداد بنجاح!', 'server'),
(859, 'ar', 'not_enough_coin', 'لا تكفي العملة!!', 'server'),
(860, 'ar', 'data_not_found', 'لم يتم العثور على بيانات!!', 'server'),
(861, 'ar', 'enter_valid_refer_code', 'الرجاء إدخال رمز الإحالة صالح!!', 'server'),
(862, 'ar', 'old_password_not_correct', 'كلمة المرور القديمة غير صحيحة.', 'server'),
(863, 'ar', 'daily_bonus_remark', 'مكافأة الفحص اليومي', 'server'),
(864, 'ar', 'spin_bonus_remark', 'مكافأة لاكي سبين', 'server'),
(865, 'ar', 'scratch_bonus_remark', 'مكافأة بطاقة الصفر', 'server'),
(866, 'ar', 'video_bonus_remark', 'تمت مشاهدة الفيديو التعليمي', 'server'),
(867, 'ar', 'article_bonus_remark', 'مكافأة قراءة المقال', 'server'),
(868, 'ar', 'offer_bonus_remark', 'عروض المكافأة المكتملة', 'server'),
(869, 'ar', 'redeem_remark', 'سحب العملة!!', 'server'),
(870, 'ar', 'game_remark', 'مكافأة اللعبة!', 'server'),
(871, 'ar', 'quiz_remark', 'مكافأة مسابقة الرياضيات!', 'server'),
(872, 'ar', 'offer_Already_Submited', 'تم تقديم العرض بالفعل', 'server'),
(873, 'ar', 'Oops_you_are_late_offer_limit_has_been_completed', 'عفوًا، لقد تأخرت لقد اكتمل حد العرض', 'server'),
(874, 'ar', 'Offer_Submit_Successfully_Bonus_will_be_receive_after_verification', 'تم إرسال العرض بنجاح سيتم استلام المكافأة بعد التحقق', 'server');

-- --------------------------------------------------------

--
-- Table structure for table `migrations`
--

CREATE TABLE `migrations` (
  `id` int(10) UNSIGNED NOT NULL,
  `migration` varchar(255) NOT NULL,
  `batch` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `migrations`
--

INSERT INTO `migrations` (`id`, `migration`, `batch`) VALUES
(1, '2019_12_14_000001_create_personal_access_tokens_table', 1);

-- --------------------------------------------------------

--
-- Table structure for table `offers`
--

CREATE TABLE `offers` (
  `id` int(11) NOT NULL,
  `offer_title` varchar(255) DEFAULT NULL,
  `offer_title_hi` varchar(255) DEFAULT NULL,
  `offer_title_ar` varchar(255) DEFAULT NULL,
  `offer_title_es` varchar(255) DEFAULT NULL,
  `offer_title_tr` varchar(255) DEFAULT NULL,
  `offer_icon` varchar(255) DEFAULT NULL,
  `item_order` int(11) NOT NULL DEFAULT 1,
  `status` int(11) NOT NULL DEFAULT 0,
  `type` varchar(255) DEFAULT NULL,
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

--
-- Dumping data for table `offers`
--

INSERT INTO `offers` (`id`, `offer_title`, `offer_title_hi`, `offer_title_ar`, `offer_title_es`, `offer_title_tr`, `offer_icon`, `item_order`, `status`, `type`, `updated_at`) VALUES
(1, 'Daily Checkin', 'दैनिक चेक इन', 'تسجيل الوصول اليومي', 'Registro diario', 'Günlük Giriş', '6502f73610556_1694693174.png', 0, 0, 'daily', '2024-01-17 17:50:44'),
(2, 'Spin Wheel', 'घूमो और जीतो', 'تدور واربح', 'Gira y gana', 'Döndür ve Kazan', '6502f7449e251_1694693188.png', 3, 0, 'spin', '2024-12-10 07:39:00'),
(3, 'Read Article', 'लेख', 'شرط', 'Artículo', 'Madde', '6502f7560bf90_1694693206.png', 2, 0, 'web', '2023-09-14 12:06:46'),
(4, 'VideoZone', 'वीडियोज़ोन', 'منطقة الفيديو', 'VideoZona', 'Video Bölgesi', '6502f76661a4a_1694693222.png', 5, 0, 'video', '2023-09-14 12:07:02'),
(5, 'Offers', 'ऑफर', 'عروض', 'Ofertas', 'Teklifler', '6502f770ddee0_1694693232.png', 4, 1, 'task', '2023-09-14 12:07:13'),
(7, 'Redeem', 'पुरस्कार', 'المكافآت', 'Recompensas', 'Ödüller', '6502f7c16627d_1694693313.png', 5, 0, 'reward', '2023-09-14 12:08:33'),
(8, 'Math Quiz', 'गणित प्रश्नोत्तरी', 'مسابقة الرياضيات', 'Prueba de Matemáticas', 'Matematik Sınavı', '6502f7d0e2760_1694693328.png', 1, 0, 'quiz', '2024-01-17 17:51:23'),
(9, 'Scratch Card', 'स्क्रैच कार्ड', 'بطاقة الصفر', 'Tarjeta rasca y gana', 'Bir çeşit şans oyunu, kazı kazan', '6502f81c901f3_1694693404.png', 3, 0, 'scratch', '2023-09-14 12:10:04'),
(10, 'Hot Offer', 'हॉट ऑफर', 'عرض ساخن', 'Oferta caliente', 'Sıcak Teklif', '6678ea1622f27_1719200278.png', 0, 0, 'hotoffer', '2024-06-24 03:37:58');

-- --------------------------------------------------------

--
-- Table structure for table `offerwall`
--

CREATE TABLE `offerwall` (
  `id` int(11) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `offerwall_slug` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `offerwall_url` text DEFAULT NULL,
  `thumb` varchar(255) DEFAULT NULL,
  `level` varchar(255) DEFAULT NULL,
  `type` varchar(255) NOT NULL DEFAULT 'web',
  `offer_type` varchar(255) NOT NULL DEFAULT 'offers',
  `card_color` varchar(255) DEFAULT NULL,
  `text_color` varchar(255) DEFAULT NULL,
  `browser_type` int(10) DEFAULT 0 COMMENT '0= in app / 1= customtab / 2 =external',
  `u_tag` varchar(255) DEFAULT NULL,
  `advid_tag` varchar(255) DEFAULT NULL,
  `uid_type` varchar(255) DEFAULT NULL,
  `p_userid` varchar(255) DEFAULT NULL,
  `p_payout` varchar(255) DEFAULT NULL,
  `p_campaing_id` varchar(255) DEFAULT NULL,
  `p_ip` varchar(255) DEFAULT NULL,
  `p_offername` varchar(255) DEFAULT NULL,
  `p_admin_payout` varchar(255) DEFAULT NULL,
  `response_code` varchar(255) DEFAULT NULL,
  `offer_complete_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `postback_url` varchar(255) DEFAULT NULL,
  `item_order` int(11) NOT NULL DEFAULT 1,
  `status` int(10) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `offerwall`
--

INSERT INTO `offerwall` (`id`, `title`, `description`, `offerwall_slug`, `offerwall_url`, `thumb`, `level`, `type`, `offer_type`, `card_color`, `text_color`, `browser_type`, `u_tag`, `advid_tag`, `uid_type`, `p_userid`, `p_payout`, `p_campaing_id`, `p_ip`, `p_offername`, `p_admin_payout`, `response_code`, `offer_complete_title`, `postback_url`, `item_order`, `status`, `created_at`, `updated_at`) VALUES
(1, 'Cpalead', 'Best offers', 'cpalead', 'https://fastsvr.com/list/518192?subid={subid}', 'CPAlead16711739551691426201_1703793277.webp', 'Easy', 'web', 'offers', '#ffffff', '#000000', 0, 'subid={subid}', NULL, 'short', '{subid}', '{virtual_currency}', '{lead_id}', '{ip_address}', '{campaign_name}', '{payout}', '201', 'Cpadlead offfer completed', '&subid={subid}&virtual_currency={virtual_currency}&ip_address={ip_address}&lead_id={lead_id}&payout={payout}&campaign_name={campaign_name}', 1, 0, '2023-12-28 19:54:37', NULL),
(2, 'Bitlab', 'complete survey', 'bitlab', 'https://web.bitlabs.ai/?uid={uid}&token=eda4bf27-7eb0-4ba2-bb07-004e15884d36', 'oGI2N72400x400_1703852060.jpg', 'Easy', 'web', 'survey', '#007bff', '#ffffff', 0, 'uid={uid}', NULL, 'full', '[UID]', '[VAL]', '[TX]', NULL, '[TYPE]', '[RAW]', '201', 'Survey Completed', '&UID=[UID]&VAL=[VAL]&TX=[TX]&TYPE=[TYPE]', 1, 0, '2023-12-29 12:14:20', NULL),
(3, 'Inbrain', 'complete survey', 'inbrain', 'https://www.surveyb.in/configuration?params=UnhnK2tNa1B0UnJFSFozdnFZQ3RwSEJSNURPaWsvZmc5Rk1HN2ZOYnhvS3E4cTdUSUtUV3A1YUdYY2p4bW4xYjJjcERZOW5jSjhqQ2JxS1JyTmtXSkJ3NEdxVnI1cGdiRDk5bStsMFpVYWUrS285d1F2SFFXeEpZellDektoU1pRWk9aZDVZeW1CYmd1dnBmY3gyMHA1WnZWdEw3WUdyN2FiY1FRc1pDaFJEUytZN2QwUnNaeGhHMm1FUkNEWURITExFa0ZWTUxWakU1dUU3amZWSDFYbVdwL0kyM1hXclIwcUkzVXA4WEFDcz0&app_uid={my_unique_test_user_id}', '0000017b175846872181ced6d23e2313_1703881051.jpg', 'Easy', 'web', 'survey', '#0c1a57', '#ffffff', 0, 'app_uid={my_unique_test_user_id}', NULL, 'full', '{PanelistId}', '{Reward}', '{RewardId}', NULL, '{RewardType}', 'RevenueAmount', '201', 'Survey Completed', '&PanelistId={PanelistId}&Reward={Reward}&RewardId={RewardId}&RewardType={RewardType}', 1, 0, '2023-12-29 20:17:31', NULL),
(4, 'CpxResearch', 'complete survey', 'cpx_research', '[{\"key\":\"App ID\",\"slug\":\"app_id\",\"value\":\"23322\"},{\"key\":\"Hash Key\",\"slug\":\"hash_key\",\"value\":\"plZ40DiwlwNNZn7iOMTz5PtL7Qhh31Jl\"}]', 'j41gmHRS400x400_1719848451.jpg', 'Easy', 'sdk', 'survey', '#0c1a57', '#ffffff', NULL, 'x', NULL, 'full', '{user_id}', '{amount_local}', '{offer_id}', '{ip_click}', NULL, '{amount_usd}', '201', 'Survey Completed', '&user_id={user_id}&amount_local={amount_local}&ip_click={ip_click}&offer_id={offer_id}&amount_usd={amount_usd}', 1, 0, '2023-12-29 20:17:31', NULL),
(5, 'Earnetize', 'Best offers', 'earnetize', 'https://wallzone.earnetize.com/?app_id=2bbdfa8&userid={uniqueUserID}', 'favicon_1720018843.jpg', 'Easy', 'web', 'offers', '#02bf7a', '#ffffff', 1, 'userid={uniqueUserID}', NULL, 'full', '{userid}', '{user_amount}', '{offer_id}', '{ip_address}', '{offer_name}', '{payout}', '201', 'Survey Completed', '&userid={userid}&user_amount={user_amount}&ip_address={ip_address}&offer_id={offer_id}&payout={payout}&offer_name={offer_name}', 1, 0, '2024-07-02 06:38:53', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `offerwall_earing`
--

CREATE TABLE `offerwall_earing` (
  `id` int(10) NOT NULL,
  `earning` varchar(255) DEFAULT NULL,
  `offerwall_name` varchar(255) DEFAULT NULL,
  `offerwall_id` int(11) DEFAULT NULL,
  `survey_id` varchar(255) DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pages`
--

CREATE TABLE `pages` (
  `id` int(11) NOT NULL,
  `slug` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `text` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `visible` int(10) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `pages`
--

INSERT INTO `pages` (`id`, `slug`, `title`, `text`, `visible`) VALUES
(1, 'privacy-policy', 'Privacy Policy', '<p><strong>Privacy Policy</strong></p>\r\n\r\n<p>This privacy policy applies to the Reward App app (hereby referred to as &quot;Application&quot;) for mobile devices that was created by Developer Name (hereby referred to as &quot;Service Provider&quot;) as a Free service. This service is intended for use &quot;AS IS&quot;.</p>\r\n\r\n<p><br />\r\n<strong>Information Collection and Use</strong></p>\r\n\r\n<p>The Application collects information when you download and use it. This information may include information such as</p>\r\n\r\n<ul>\r\n	<li>Your device&#39;s Internet Protocol address (e.g. IP address)</li>\r\n	<li>The operating system you use on your mobile device</li>\r\n</ul>\r\n\r\n<p>&nbsp;</p>\r\n\r\n<p>The Application does not gather precise information about the location of your mobile device.</p>\r\n\r\n<p>The Service Provider may use the information you provided to contact you from time to time to provide you with important information, required notices and marketing promotions.</p>\r\n\r\n<p>For a better experience, while using the Application, the Service Provider may require you to provide us with certain personally identifiable information, including but not limited to name,email,ip,device id,phone. The information that the Service Provider request will be retained by them and used as described in this privacy policy.</p>\r\n\r\n<p><br />\r\n<strong>Links to third party sites / services</strong></p>\r\n\r\n<p>Reward App Site/ App may include links to other websites or apps. Such sites are governed by their respective privacy policies, which are beyond our control. Once you click on those links, use of any information you provide is governed by the privacy policy of the operator of the site you are visiting. That policy may differ from ours. If you can&#39;t find the privacy policy of any of these sites via a link from the site&#39;s homepage, you should contact the site directly for more information. Any information you provide directly to a third party merchant; website or application is not covered by this privacy notice. We are not responsible for the privacy or security practices of merchants or other third parties with whom you choose to share your personal information directly. We encourage you to review the privacy policies of any third party to whom you choose to share your personal information directly.</p>\r\n\r\n<p><strong>Information Security</strong></p>\r\n\r\n<p>Reward App has security measures in place to protect the loss, misuse, and alteration of the information under our control. Whenever you change or access your account information, we offer the use of a secure server. Once your information is in our possession we adhere to strict security guidelines, protecting it against unauthorized access.</p>\r\n\r\n<p><br />\r\n<strong>Data Retention Policy</strong></p>\r\n\r\n<p>The Service Provider will retain User Provided data for as long as you use the Application and for a reasonable time thereafter. If you&#39;d like them to delete User Provided Data that you have provided via the Application, please contact them at email@gmail.com and they will respond in a reasonable time.</p>\r\n\r\n<p><br />\r\n<strong>Security</strong></p>\r\n\r\n<p>The Service Provider is concerned about safeguarding the confidentiality of your information. The Service Provider provides physical, electronic, and procedural safeguards to protect information the Service Provider processes and maintains.</p>\r\n\r\n<p><br />\r\n<strong>Changes</strong></p>\r\n\r\n<p>This Privacy Policy may be updated from time to time for any reason. The Service Provider will notify you of any changes to the Privacy Policy by updating this page with the new Privacy Policy. You are advised to consult this Privacy Policy regularly for any changes, as continued use is deemed approval of all changes.</p>\r\n\r\n<p><br />\r\n<strong>Your Consent</strong></p>\r\n\r\n<p>By using the Application, you are consenting to the processing of your information as set forth in this Privacy Policy now and as amended by us.</p>\r\n\r\n<p><br />\r\n<strong>Contact Us</strong></p>\r\n\r\n<p>If you have any questions regarding privacy while using the Application, or have questions about the practices, please contact the Service Provider via email at email@gmail.com.<br />\r\n&nbsp;</p>\r\n\r\n<p>This privacy policy is effective as of 2024-12-09</p>', 0),
(2, 'terms-conditions', 'Terms and Condition', '<!DOCTYPE html>\r\n    <html>\r\n    <head>\r\n      <meta charset=\'utf-8\'>\r\n      <meta name=\'viewport\' content=\'width=device-width\'>\r\n      <title>Terms &amp; Conditions</title>\r\n      <style> body { font-family: \'Helvetica Neue\', Helvetica, Arial, sans-serif; padding:1em; } </style>\r\n    </head>\r\n    <body>\r\n    <strong>Terms &amp; Conditions</strong><br><p>These terms and conditions applies to the Reward App app (hereby referred to as \"Application\") for mobile devices that was created by Developer Name (hereby referred to as \"Service Provider\") as a Free service.</p><br><p>Upon downloading or utilizing the Application, you are automatically agreeing to the following terms. It is strongly advised that you thoroughly read and understand these terms prior to using the Application. Unauthorized copying, modification of the Application, any part of the Application, or our trademarks is strictly prohibited. Any attempts to extract the source code of the Application, translate the Application into other languages, or create derivative versions are not permitted. All trademarks, copyrights, database rights, and other intellectual property rights related to the Application remain the property of the Service Provider.</p><br><p>The Service Provider is dedicated to ensuring that the Application is as beneficial and efficient as possible. As such, they reserve the right to modify the Application or charge for their services at any time and for any reason. The Service Provider assures you that any charges for the Application or its services will be clearly communicated to you.</p><br><p>The Application stores and processes personal data that you have provided to the Service Provider in order to provide the Service. It is your responsibility to maintain the security of your phone and access to the Application. The Service Provider strongly advise against jailbreaking or rooting your phone, which involves removing software restrictions and limitations imposed by the official operating system of your device. Such actions could expose your phone to malware, viruses, malicious programs, compromise your phone\'s security features, and may result in the Application not functioning correctly or at all.</p><div><p>Please note that the Application utilizes third-party services that have their own Terms and Conditions. Below are the links to the Terms and Conditions of the third-party service providers used by the Application:</p><ul><li><a href=\"https://policies.google.com/terms\" target=\"_blank\" rel=\"noopener noreferrer\">Google Play Services</a></li><li><a href=\"https://developers.google.com/admob/terms\" target=\"_blank\" rel=\"noopener noreferrer\">AdMob</a></li><li><a href=\"https://www.google.com/analytics/terms/\" target=\"_blank\" rel=\"noopener noreferrer\">Google Analytics for Firebase</a></li><li><a href=\"https://firebase.google.com/terms/crashlytics\" target=\"_blank\" rel=\"noopener noreferrer\">Firebase Crashlytics</a></li><li><a href=\"https://www.facebook.com/legal/terms/plain_text_terms\" target=\"_blank\" rel=\"noopener noreferrer\">Facebook</a></li><!----><!----><!----><!----><!----><!----><li><a href=\"https://unity3d.com/legal/terms-of-service\" target=\"_blank\" rel=\"noopener noreferrer\">Unity</a></li><!----><!----><li><a href=\"https://onesignal.com/tos\" target=\"_blank\" rel=\"noopener noreferrer\">One Signal</a></li><!----><!----><li><a href=\"https://www.applovin.com/terms/\" target=\"_blank\" rel=\"noopener noreferrer\">AppLovin</a></li><!----><!----><!----><!----><!----><!----><!----><!----><!----><!----><!----><!----><!----><!----></ul></div><br><p>Please be aware that the Service Provider does not assume responsibility for certain aspects. Some functions of the Application require an active internet connection, which can be Wi-Fi or provided by your mobile network provider. The Service Provider cannot be held responsible if the Application does not function at full capacity due to lack of access to Wi-Fi or if you have exhausted your data allowance.</p><br><p>If you are using the application outside of a Wi-Fi area, please be aware that your mobile network provider\'s agreement terms still apply. Consequently, you may incur charges from your mobile provider for data usage during the connection to the application, or other third-party charges. By using the application, you accept responsibility for any such charges, including roaming data charges if you use the application outside of your home territory (i.e., region or country) without disabling data roaming. If you are not the bill payer for the device on which you are using the application, they assume that you have obtained permission from the bill payer.</p><br><p>Similarly, the Service Provider cannot always assume responsibility for your usage of the application. For instance, it is your responsibility to ensure that your device remains charged. If your device runs out of battery and you are unable to access the Service, the Service Provider cannot be held responsible.</p><br><p>In terms of the Service Provider\'s responsibility for your use of the application, it is important to note that while they strive to ensure that it is updated and accurate at all times, they do rely on third parties to provide information to them so that they can make it available to you. The Service Provider accepts no liability for any loss, direct or indirect, that you experience as a result of relying entirely on this functionality of the application.</p><br><p>The Service Provider may wish to update the application at some point. The application is currently available as per the requirements for the operating system (and for any additional systems they decide to extend the availability of the application to) may change, and you will need to download the updates if you want to continue using the application. The Service Provider does not guarantee that it will always update the application so that it is relevant to you and/or compatible with the particular operating system version installed on your device. However, you agree to always accept updates to the application when offered to you. The Service Provider may also wish to cease providing the application and may terminate its use at any time without providing termination notice to you. Unless they inform you otherwise, upon any termination, (a) the rights and licenses granted to you in these terms will end; (b) you must cease using the application, and (if necessary) delete it from your device.</p><br><strong>Changes to These Terms and Conditions</strong><p>The Service Provider may periodically update their Terms and Conditions. Therefore, you are advised to review this page regularly for any changes. The Service Provider will notify you of any changes by posting the new Terms and Conditions on this page.</p><br><p>These terms and conditions are effective as of 2024-12-09</p><br><strong>Contact Us</strong><p>If you have any questions or suggestions about the Terms and Conditions, please do not hesitate to contact the Service Provider at email@gmail.com.</p><hr><p>This Terms and Conditions page was generated by <a href=\"https://app-privacy-policy-generator.nisrulz.com/\" target=\"_blank\" rel=\"noopener noreferrer\">App Privacy Policy Generator</a></p>\r\n    </body>\r\n    </html>', 0),
(3, 'account-data-deletion', 'Account Deletion', '<h1><strong>Account Data&nbsp;Deletion</strong></h1>\r\n\r\n<p>for account data delete you need to provide us details realted to your account&nbsp;</p>\r\n\r\n<p><span class=\"marker\"><strong>Share your Name,Account Email on our support email : support@reward.com.</strong></span></p>\r\n\r\n<p>your data will be delete in 7 business days.</p>', 0);

-- --------------------------------------------------------

--
-- Table structure for table `password_reset`
--

CREATE TABLE `password_reset` (
  `id` int(11) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `otp` varchar(255) DEFAULT NULL,
  `token` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `personal_access_tokens`
--

CREATE TABLE `personal_access_tokens` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `tokenable_type` varchar(255) NOT NULL,
  `tokenable_id` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `token` varchar(64) NOT NULL,
  `abilities` text DEFAULT NULL,
  `last_used_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `personal_access_tokens`
--

INSERT INTO `personal_access_tokens` (`id`, `tokenable_type`, `tokenable_id`, `name`, `token`, `abilities`, `last_used_at`, `created_at`, `updated_at`) VALUES
(51, 'App\\Models\\Users', '109039823339211477782', 'my-app-token', '889a6862a6c305870c4cfeec980bb3afa31196ff9e36716e987fe2bceb0c5957', '[\"*\"]', '2025-06-12 05:57:47', '2025-06-12 05:56:17', '2025-06-12 05:57:47');

-- --------------------------------------------------------

--
-- Table structure for table `recharge_request`
--

CREATE TABLE `recharge_request` (
  `request_id` int(11) NOT NULL,
  `r_id` int(10) DEFAULT NULL,
  `c_id` int(10) DEFAULT NULL,
  `mobile_no` varchar(255) DEFAULT NULL,
  `amount` varchar(255) DEFAULT NULL,
  `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `orginal_amount` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `date` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `redeem`
--

CREATE TABLE `redeem` (
  `id` int(11) NOT NULL,
  `cat` int(10) DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `image` varchar(255) NOT NULL,
  `description` varchar(255) NOT NULL,
  `points` varchar(255) NOT NULL,
  `pointvalue` varchar(255) NOT NULL,
  `hint` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `input_type` int(20) NOT NULL DEFAULT 0 COMMENT '0=text,1=email,2=number',
  `status` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `redeem_cat`
--

CREATE TABLE `redeem_cat` (
  `id` int(11) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image` varchar(100) DEFAULT NULL,
  `item_order` int(10) DEFAULT 1,
  `status` int(5) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `redeem_cat`
--

INSERT INTO `redeem_cat` (`id`, `title`, `image`, `item_order`, `status`) VALUES
(1, 'UPI', '6756e04ddd9e8.png', 1, 0),
(2, 'Google Play Gift Card', '6756e0f9365a2.png', 1, 0),
(3, 'Amazon Gift Card', 'aforamazondefaultchildnotoemailinmainCB485944111_1733737010.png', 1, 0),
(4, 'Paypal Gift Card', '6756c4849a395.png', 1, 0),
(6, 'Binance', '6756f3aff2ead.webp', 1, 0);

-- --------------------------------------------------------

--
-- Table structure for table `setting`
--

CREATE TABLE `setting` (
  `id` int(11) NOT NULL,
  `privacy_policy` varchar(255) CHARACTER SET latin1 COLLATE latin1_bin DEFAULT NULL,
  `app_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `app_version` varchar(255) DEFAULT NULL,
  `app_author` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `app_email` varchar(100) DEFAULT NULL,
  `app_icon` varchar(255) DEFAULT NULL,
  `app_website` varchar(100) DEFAULT NULL,
  `app_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `startappid` varchar(255) DEFAULT NULL,
  `banner_type` varchar(255) DEFAULT NULL,
  `bannerid` varchar(255) DEFAULT NULL,
  `interstital` varchar(255) DEFAULT NULL,
  `interstital_count` varchar(255) DEFAULT NULL,
  `interstital_ID` varchar(255) DEFAULT NULL,
  `interstital_type` varchar(255) DEFAULT NULL,
  `share_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `up_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `up_link` varchar(255) DEFAULT NULL,
  `up_mode` varchar(30) DEFAULT NULL,
  `up_status` varchar(255) DEFAULT NULL,
  `up_version` varchar(255) DEFAULT NULL,
  `up_btn` varchar(255) DEFAULT NULL,
  `nativeType` varchar(255) NOT NULL DEFAULT 'off',
  `nativeCount` int(11) NOT NULL DEFAULT 3,
  `nativeId` varchar(255) DEFAULT NULL,
  `homepage` int(10) NOT NULL DEFAULT 0,
  `ui_style` int(10) NOT NULL DEFAULT 1,
  `offerwall_style` int(11) NOT NULL DEFAULT 0,
  `offerwall_layout` int(10) NOT NULL DEFAULT 0,
  `survey_style` int(10) NOT NULL DEFAULT 0,
  `survey_layout` int(10) NOT NULL DEFAULT 0,
  `adConfig` text DEFAULT NULL,
  `active_ad` varchar(150) DEFAULT NULL,
  `deactive_ad` varchar(150) DEFAULT NULL,
  `banner` tinyint(1) NOT NULL DEFAULT 0,
  `banner_id` varchar(255) DEFAULT NULL,
  `inter` tinyint(1) NOT NULL DEFAULT 0,
  `inter_id` varchar(255) DEFAULT NULL,
  `native` tinyint(1) NOT NULL DEFAULT 0,
  `native_id` varchar(255) DEFAULT NULL,
  `ad_not_load_credit` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `setting`
--

INSERT INTO `setting` (`id`, `privacy_policy`, `app_name`, `app_version`, `app_author`, `app_email`, `app_icon`, `app_website`, `app_description`, `startappid`, `banner_type`, `bannerid`, `interstital`, `interstital_count`, `interstital_ID`, `interstital_type`, `share_msg`, `up_msg`, `up_link`, `up_mode`, `up_status`, `up_version`, `up_btn`, `nativeType`, `nativeCount`, `nativeId`, `homepage`, `ui_style`, `offerwall_style`, `offerwall_layout`, `survey_style`, `survey_layout`, `adConfig`, `active_ad`, `deactive_ad`, `banner`, `banner_id`, `inter`, `inter_id`, `native`, `native_id`, `ad_not_load_credit`) VALUES
(1, 'https://www.google.com/', 'Reward Ap', '5.0', 'Tech Sumer', 'contactus@gmail', 'favicon.png', 'https://www.goo', '<ol>\r\n	<li>Android Reward App + Api Offers is a best app fro user who want to earn cash. there many option for earn cash user can earn cash via download app + invite friend also earn with watch video earn simple app beautiful interface with admin panela</li>\r\n</ol>\r\n\r\n<p>&nbsp;</p>', '208341680', 'applovin', 'e8e7e4099f3e3592', 'true', '2', 'Android_Interstitial', 'unity', '<p>💰💰💰💰 ✅ Earn Paypal Rewards, Pubg UC, Freefire Diamonds ✅ Invite your friend Earn ✅ Download Now&nbsp;</p>', 'New Update Available please update to latest version\r\nbug fixed**', 'https://drive.google.com/file/d/1aTRVowjeP5LSIKHbQBvKS1TjazxNUQsH/view?usp=sharing', 0, 'false', '2', 'false', 'startapp', 3, 'ca-app-pub-3940256099942544/2247696110', 7, 0, 0, 0, 0, 0, '[{\"admob_app_id\":\"ca-app-pub-3940256099942544~3347511713\",\"admob_adtype\":\"off\",\"au_admob\":\"ca-app-pub-3940256099942544\\/5224354917\",\"fb_adtype\":\"off\",\"au_fb\":\"xxxx\",\"applovin_adtype\":\"inter\",\"au_applovin\":\"284a92e50287b90b\",\"unity_gameid\":\"3774315\",\"unity_adtype\":\"reward\",\"au_unity\":\"Android_Rewarded\",\"ironsource_key\":\"1d3745efd\",\"iron_adtype\":\"off\",\"startio_id\":\"208341680\",\"ad_startio\":\"on\",\"ad_not_load_credit\":\"on\"}]', '[\"7_r\",\"3_i\",\"3_r\",\"2_i\",\"2_r\"]', '[\"1_i\",\"7_i\",\"1_r\"]', 1, 'ca-app-pub-3940256099942544/9214589741', 3, 'Android_Interstitial', 1, 'ca-app-pub-3940256099942544/5224354917', 0);

-- --------------------------------------------------------

--
-- Table structure for table `social_link`
--

CREATE TABLE `social_link` (
  `id` int(11) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `url` varchar(255) DEFAULT NULL,
  `status` int(10) DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

-- --------------------------------------------------------

--
-- Table structure for table `task`
--

CREATE TABLE `task` (
  `id` int(11) NOT NULL,
  `type` varchar(255) DEFAULT NULL,
  `task_id` varchar(255) DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `update_at` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;



-- --------------------------------------------------------

--
-- Table structure for table `transaction`
--

CREATE TABLE `transaction` (
  `id` int(11) NOT NULL,
  `tran_type` varchar(50) NOT NULL DEFAULT 'credit',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `api_type` varchar(50) DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `ip` varchar(255) DEFAULT NULL,
  `offer_id` varchar(255) DEFAULT NULL,
  `amount` int(11) DEFAULT NULL,
  `remained_balance` varchar(255) DEFAULT NULL,
  `remarks` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `admin_remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `inserted_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `transaction`
--


-- --------------------------------------------------------

--
-- Table structure for table `weblink`
--

CREATE TABLE `weblink` (
  `id` int(11) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `url` varchar(255) NOT NULL,
  `point` varchar(255) NOT NULL,
  `views` int(11) NOT NULL DEFAULT 0,
  `timer` varchar(255) NOT NULL,
  `browser_type` int(255) NOT NULL DEFAULT 0 COMMENT '0=inapp | 1= customtab',
  `status` int(11) NOT NULL DEFAULT 0,
  `inserted_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `weblink`
--

-- --------------------------------------------------------

--
-- Table structure for table `wheel_points`
--

CREATE TABLE `wheel_points` (
  `id` int(11) NOT NULL,
  `position_1` varchar(255) NOT NULL,
  `position_2` varchar(255) NOT NULL,
  `position_3` varchar(255) NOT NULL,
  `position_4` varchar(255) NOT NULL,
  `position_5` varchar(255) NOT NULL,
  `position_6` varchar(255) NOT NULL,
  `position_7` varchar(255) NOT NULL,
  `position_8` varchar(255) NOT NULL,
  `pc_1` varchar(255) NOT NULL,
  `pc_2` varchar(255) NOT NULL,
  `pc_3` varchar(255) NOT NULL,
  `pc_4` varchar(255) NOT NULL,
  `pc_5` varchar(255) NOT NULL,
  `pc_6` varchar(255) NOT NULL,
  `pc_7` varchar(255) NOT NULL,
  `pc_8` varchar(255) NOT NULL
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `wheel_points`
--

INSERT INTO `wheel_points` (`id`, `position_1`, `position_2`, `position_3`, `position_4`, `position_5`, `position_6`, `position_7`, `position_8`, `pc_1`, `pc_2`, `pc_3`, `pc_4`, `pc_5`, `pc_6`, `pc_7`, `pc_8`) VALUES
(1, '393', '11', '5', '15', '10', '8', '7', '5', '#1a6fee', '#6ccfbd', '#e44d5c', '#636363', '#6ccfbd', '#1cbae1', '#8e86c2', '#e64b5d');

-- --------------------------------------------------------

--
-- Table structure for table `youtube_video`
--

CREATE TABLE `youtube_video` (
  `id` int(11) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `video_id` varchar(255) DEFAULT NULL,
  `url` varchar(255) DEFAULT NULL,
  `timer` varchar(255) NOT NULL,
  `browser_type` int(255) NOT NULL DEFAULT 0 COMMENT '0=inapp | 1= customtab',
  `point` varchar(255) NOT NULL,
  `views` int(11) NOT NULL DEFAULT 0,
  `status` int(11) NOT NULL DEFAULT 0,
  `insert_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=MyISAM DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `youtube_video`
--


--
-- Indexes for dumped tables
--

--
-- Indexes for table `account_delete_request`
--
ALTER TABLE `account_delete_request`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `admin_setting`
--
ALTER TABLE `admin_setting`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `ad_network`
--
ALTER TABLE `ad_network`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `appsname`
--
ALTER TABLE `appsname`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `app_setting`
--
ALTER TABLE `app_setting`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `customer`
--
ALTER TABLE `customer`
  ADD PRIMARY KEY (`cust_id`);

--
-- Indexes for table `daily_points`
--
ALTER TABLE `daily_points`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `employees`
--
ALTER TABLE `employees`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `feedback`
--
ALTER TABLE `feedback`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `frontend`
--
ALTER TABLE `frontend`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `games`
--
ALTER TABLE `games`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `global_msg`
--
ALTER TABLE `global_msg`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `home_banner`
--
ALTER TABLE `home_banner`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `hotoffer_data`
--
ALTER TABLE `hotoffer_data`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `hot_offer`
--
ALTER TABLE `hot_offer`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `lang`
--
ALTER TABLE `lang`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `lang_text`
--
ALTER TABLE `lang_text`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `migrations`
--
ALTER TABLE `migrations`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `offers`
--
ALTER TABLE `offers`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `offerwall`
--
ALTER TABLE `offerwall`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `offerwall_earing`
--
ALTER TABLE `offerwall_earing`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `pages`
--
ALTER TABLE `pages`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `password_reset`
--
ALTER TABLE `password_reset`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `personal_access_tokens_token_unique` (`token`),
  ADD KEY `personal_access_tokens_tokenable_type_tokenable_id_index` (`tokenable_type`);

--
-- Indexes for table `recharge_request`
--
ALTER TABLE `recharge_request`
  ADD PRIMARY KEY (`request_id`);

--
-- Indexes for table `redeem`
--
ALTER TABLE `redeem`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `redeem_cat`
--
ALTER TABLE `redeem_cat`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `setting`
--
ALTER TABLE `setting`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `social_link`
--
ALTER TABLE `social_link`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `task`
--
ALTER TABLE `task`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `transaction`
--
ALTER TABLE `transaction`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `weblink`
--
ALTER TABLE `weblink`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `wheel_points`
--
ALTER TABLE `wheel_points`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `youtube_video`
--
ALTER TABLE `youtube_video`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `account_delete_request`
--
ALTER TABLE `account_delete_request`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `admin_setting`
--
ALTER TABLE `admin_setting`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `ad_network`
--
ALTER TABLE `ad_network`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `appsname`
--
ALTER TABLE `appsname`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `app_setting`
--
ALTER TABLE `app_setting`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `customer`
--
ALTER TABLE `customer`
  MODIFY `cust_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `daily_points`
--
ALTER TABLE `daily_points`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `employees`
--
ALTER TABLE `employees`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `feedback`
--
ALTER TABLE `feedback`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `frontend`
--
ALTER TABLE `frontend`
  MODIFY `id` int(15) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `games`
--
ALTER TABLE `games`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `global_msg`
--
ALTER TABLE `global_msg`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `home_banner`
--
ALTER TABLE `home_banner`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `hotoffer_data`
--
ALTER TABLE `hotoffer_data`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `hot_offer`
--
ALTER TABLE `hot_offer`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `lang`
--
ALTER TABLE `lang`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `lang_text`
--
ALTER TABLE `lang_text`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=875;

--
-- AUTO_INCREMENT for table `migrations`
--
ALTER TABLE `migrations`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `offers`
--
ALTER TABLE `offers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `offerwall`
--
ALTER TABLE `offerwall`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `offerwall_earing`
--
ALTER TABLE `offerwall_earing`
  MODIFY `id` int(10) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pages`
--
ALTER TABLE `pages`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `password_reset`
--
ALTER TABLE `password_reset`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=52;

--
-- AUTO_INCREMENT for table `recharge_request`
--
ALTER TABLE `recharge_request`
  MODIFY `request_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `redeem`
--
ALTER TABLE `redeem`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `redeem_cat`
--
ALTER TABLE `redeem_cat`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `setting`
--
ALTER TABLE `setting`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `social_link`
--
ALTER TABLE `social_link`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `task`
--
ALTER TABLE `task`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `transaction`
--
ALTER TABLE `transaction`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `weblink`
--
ALTER TABLE `weblink`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `wheel_points`
--
ALTER TABLE `wheel_points`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `youtube_video`
--
ALTER TABLE `youtube_video`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

ALTER TABLE `setting` CHANGE `banner_id` `banner_id` VARCHAR(255) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL, CHANGE `inter_id` `inter_id` VARCHAR(255) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL, CHANGE `native_id` `native_id` VARCHAR(255) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL;
ALTER TABLE `setting` ADD `app_feature` VARCHAR(355) NULL DEFAULT NULL AFTER `ad_not_load_credit`;
ALTER TABLE `app_setting` ADD `block_country` TINYINT(1) NOT NULL DEFAULT '0' AFTER `game_coin`;

UPDATE `setting` SET `app_feature` = 'h_ofr,s_in' WHERE `setting`.`id` = 1;