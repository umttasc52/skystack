<?php

namespace App\Http\Controllers\Api\v1;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Image;
use App\Models\Users;
use Carbon\Carbon;
use App\Services\CacheManager;
use Illuminate\Filesystem\Cache;

class Helper extends Controller
{
    
    public static function insActivity($type, $coin, $total, $id)
        {
            $msg = "";
            switch ($type) {
                case 'daily':
                    $msg = "Daily Checkin";
                    $remark = ApiResponse::getResponseMsg('daily_bonus_remark');
                    break;

                case 'spn':
                    $msg = "Lucky Spin";
                    $remark = ApiResponse::getResponseMsg('spin_bonus_remark');
                    break;
                
                case 'scratch':
                    $msg = "Scratch Card";
                    $remark = ApiResponse::getResponseMsg('scratch_bonus_remark');
                    break;

                case 'video':
                    $msg = "Video Tutorial";
                    $remark = ApiResponse::getResponseMsg('video_bonus_remark');
                    break;

                case 'web':
                    $msg = "Article";
                    $remark = ApiResponse::getResponseMsg('article_bonus_remark');
                    break;

                case 'app':
                    $msg = "Offers";
                    $remark = ApiResponse::getResponseMsg('offer_bonus_remark');
                    break;

                case 'redeem':
                    $msg = "Redeem";
                    $remark = ApiResponse::getResponseMsg('redeem_remark');
                    break;

                case 'game':
                    $msg = "Game";
                    $remark = ApiResponse::getResponseMsg('game_remark');
                    break;
                case 'math':
                    $msg = "Quiz";
                    $remark = ApiResponse::getResponseMsg('quiz_remark');
                    break;
            }


            DB::table('transaction')->insert([
                'tran_type' => 'credit',
                'user_id' => $id,
                'amount' => $coin,
                'type' => $msg,
                'ip' => Helper::getUserIpAddr(),
                'remained_balance' => $total,
                'remarks' => $remark,
                'inserted_at'=>Carbon::now()
            ]);
    }

    public static function countTask($type, $taskid, $uid, $date)
    {
        if ($date == null) {
            return DB::table('task')->where(['type' => $type, 'task_id' => $taskid, 'user_id' => $uid])->exists();
        } else {
            return DB::table('task')->where(['type' => $type, 'task_id' => $taskid, 'user_id' => $uid])->whereDate('created_at', Carbon::now())->exists();
        }
    }

    public static function taskLog($type, $taskid, $uid)
    {
        DB::table('task')->insert(['type' => $type, 'task_id' => $taskid, 'user_id' => $uid]);
    }
    

    public static function getUserIpAddr()
    {
        $ipaddress = '';
        if (isset($_SERVER['HTTP_CLIENT_IP']))
            $ipaddress = $_SERVER['HTTP_CLIENT_IP'];
        else if (isset($_SERVER['HTTP_X_FORWARDED_FOR']))
            $ipaddress = $_SERVER['HTTP_X_FORWARDED_FOR'];
        else if (isset($_SERVER['HTTP_X_FORWARDED']))
            $ipaddress = $_SERVER['HTTP_X_FORWARDED'];
        else if (isset($_SERVER['HTTP_FORWARDED_FOR']))
            $ipaddress = $_SERVER['HTTP_FORWARDED_FOR'];
        else if (isset($_SERVER['HTTP_FORWARDED']))
            $ipaddress = $_SERVER['HTTP_FORWARDED'];
        else if (isset($_SERVER['REMOTE_ADDR']))
            $ipaddress = $_SERVER['REMOTE_ADDR'];
        else
            $ipaddress = 'UNKNOWN';
        return $ipaddress;
    }
}