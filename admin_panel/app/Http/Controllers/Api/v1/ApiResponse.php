<?php

namespace App\Http\Controllers\Api\v1;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use DB;
use Image;
use App\Models\Users;
use Carbon\Carbon;
use App\Services\CacheManager;
use Illuminate\Filesystem\Cache;

class ApiResponse extends Controller
{

    public static function respError($msg)
    {
        return response(['msg' => $msg, 'code' => 400]);
    }

    public static  function getResponseMsg($key){
        $lang=(request()->header('lang')==null || request()->header('lang')=='') ? 'en' : request()->header('lang');
        return DB::table('lang_text')->where(['lang'=>$lang,'txt_key'=>$key])->value('txt_value');
    }

    public static  function respOk($msg, $coin)
    {
        return response(['msg' => $msg, 'balance' => round($coin), 'code' => 201]);
    }


    public static function respSpinOk($count, $limit,$interval)
    {
        return response(['count' => $count, 'limit' => $limit,'interval'=>$interval, 'code' => 201]);
    }

}