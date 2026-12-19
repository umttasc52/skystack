<?php

namespace App\Http\Controllers\Api\v1;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use DB;
use Image;
use App\User;
use Carbon\Carbon;
use App\Http\Controllers\Auth;
use App\Services\CacheManager;
use Illuminate\Filesystem\Cache;

class RequestHandler extends Controller
{
    public function request_handler(Request $req)
    {
        $req = Auth\Lib::decrypt(urldecode(request()->data));
        
        if($req==null){
            return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
        }
        
        $uid = $req['ex_id'];
        $taskId = $req['id'];
        $type = $req['type'];
        $date = Carbon::now();
        $count = 0;

        switch ($type) {
            case 22:
                return Redeem::redeemNew($req);
                break;

            case 3:
                return Rewards::daily($uid);
                break;

            case 4:
                return Task::checkSpinLimit($uid, $taskId);
                break;
 
            case 6:
                return Task::getVideoTask($uid);
                break;

            case 7:
                return Task::getWebTask($uid);
                break;

            case 8:
                return Rewards::creditSpin($uid, $taskId, $req['ex']);
                break;

            case 9:
                return Rewards::creditWeb($uid, $taskId);
                break;

            case 10:
                return Rewards::creditVideo($uid, $taskId);
                break;

            case 12:
                return Redeem::history($uid);
                break;

            case 13:
                return Redeem::rewardHistory($uid);
                break;

            case 14:
                return Rewards::creditGame($uid, $taskId);
                break;

        }
    }
}