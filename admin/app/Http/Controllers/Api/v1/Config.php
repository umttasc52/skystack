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

class Config extends Controller
{
    function get_lang(){
        return response(DB::table('lang')->where('status',0)->get());
    }

            
    function get_lang_data($lang){
        return response(DB::table('lang_text')->where('type','!=','server')->where('lang',$lang)->select('txt_value')->get());
    }

    
    public function get_configv2()
    {
       
        $data = CacheManager::getConfig();
        $vpn = CacheManager::getVpn()->isVpn;
        $ads = CacheManager::getAds();
     
        
        if ($data) {
            return response([
                'data' => $data,
                'vpn'=>$vpn,
                'ads'=>$ads,
                'ref'=>env('ref'),
                'success' => 1
            ]);
        } else {
            return response(['data' => $this->getResponseMsg('data_not_found'), 'success' => 0]);
        }
    }

    public function get_config()
    {
        $data = DB::table('setting')->where('id', 1)->select('adConfig',
        'homepage',
        'nativeId',
        'nativeCount',
        'nativeType',
        'up_btn',
        'up_version',
        'up_status',
        'up_mode',
        'up_link',
        'up_msg',
        'share_msg',
        'interstital_type',
        'interstital_ID',
        'interstital_count',
        'interstital',
        'bannerid',
        'banner_type',
        'app_email',
        'app_author',
        'app_description',
        'ui_style'
        )->get();
        
        $vpn = DB::table('app_setting')->where('id', 1)->select('isVpn')->get();
        
        if ($data) {
            return response(['data' => $data,'vpn'=>$vpn[0]->isVpn, 'success' => 1]);
        } else {
            return response(['data' => $this->getResponseMsg('data_not_found'), 'success' => 0]);
        }
    }
}