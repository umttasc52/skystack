<?php

use App\Http\Controllers\Api\v1\Config;
use App\Http\Controllers\Api\v1\Task;
use App\Http\Controllers\Api\v1\OfferController;
use App\Http\Controllers\Api\v1\Redeem;
use App\Http\Controllers\Api\v1\UserAuth;
use App\Http\Controllers\Api\v1\Rewards;
use App\Http\Controllers\Api\v1\RequestHandler;
use Illuminate\Support\Facades\Route;


/*
|--------------------------------------------------------------------------
| API Routes
|--------------------------------------------------------------------------
|
| Here is where you can register API routes for your application. These
| routes are loaded by the RouteServiceProvider within a group which
| is assigned the "api" middleware group. Enjoy building your API!
|
*/

// v1 api

Route::group(['middleware' => 'auth:sanctum','prefix'=>'v1/'], function(){
    //All secure URL's
    
    Route::get('sldiebanner', [Task::class,'sldiebanner']);
    Route::get('redeem', [Task::class,'fetch_rewards']);
    Route::get('games', [Task::class,'games']); // old
    Route::get('leaderboard', [Task::class,'leaderboard']); // old
    Route::get('offers', [Task::class,'offers']);
    Route::get('get_spin', [Task::class,'get_spin']);
    Route::get('hotoffer/{id}', [Task::class,'get_hotoffer']);


    Route::get('offerwall', [Task::class,'get_offerwall']);
    Route::get('get_refer_list/{refid}', [Task::class,'get_refer_list']);
    Route::get('social-links', [Task::class,'get_social_link']);
    Route::get('global_msg/{id}', [Task::class,'get_global_msg']);
    Route::get('global_msg/status/{id}', [Task::class,'global_msg_update']);

    
    Route::get('redeem_cat', [Redeem::class,'getRedeemCat']);
    Route::get('redeem_by_cat/{id}', [Redeem::class,'fetch_rewards_by_cat']);


   Route::post('datas', [RequestHandler::class,'request_handler']);
   
    Route::post('update-profile-pass', [UserAuth::class,'rupdate_profile_passt']);
    Route::post('update-profile', [UserAuth::class,'update_profile']);

    
    Route::post('submit_hotoffer', [Rewards::class,'submit_hotoffer']);
    
    
    });
    
   Route::prefix('v1/')->group(function () {
      Route::get('/offer_cr/{id}',[OfferController::class,'offerwall_credit']);
         
      Route::get('config', [Config::class,'get_config']);
      Route::get('configv2', [Config::class,'get_configv2']);
      Route::get('get_lang', [Config::class,'get_lang']);
      Route::get('get_lang_data/{lang}', [Config::class,'get_lang_data']);


      Route::post('reset-password', [UserAuth::class,'reset']);
      Route::post('verify-otp', [UserAuth::class,'verify']);
      Route::post('update_password', [UserAuth::class,'update_password']);
      Route::post('user', [UserAuth::class,'index']);
      Route::get('send_Verfiyotp/{email}', [UserAuth::class,'send_Verfiyotp']);
   });

    
    
    