<?php

namespace App\Http\Controllers\Api\v1;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Image;
use App\Models\Users;
use App\Models\TaskApi;
use App\Models\Video;
use App\Models\Offerwall;
use App\Models\Apps;
use App\Models\RedeemCat;
use App\Models\Weblink;
use App\Models\Social;
use App\User;
use Carbon\Carbon;
use App\Http\Controllers\Auth;
use App\Services\CacheManager;
use Illuminate\Filesystem\Cache;

class Task extends Controller
{


    public static function get_hotoffer($id)
    {
        $data = DB::select('Select hot_offer.id,hot_offer.title,coin,hot_offer.image,hot_offer.url,hot_offer.description
                    from hot_offer left outer join hotoffer_data on
                hotoffer_data.user_id =:ids and hot_offer.id = hotoffer_data.task_id
                where hot_offer.status=0 and
                hotoffer_data.task_id is NULL and hot_offer.status=0
                ORDER BY hot_offer.id DESC limit 15', ['ids' => $id]);
        return response()->json($data);
    }

    function get_offerwall()
    {
        return response(CacheManager::getOfferwall());
    }

    function get_spin()
    {
        $spin = CacheManager::getSpin();
        return response(['spin' => $spin, 'success' => 1]);
    }

    public static function checkSpinLimit($uid, $taskId)
    {
        $user = Users::where('uid', $uid)
            ->select('spn', 'math', 'scratch')->first();
        if ($taskId == 1) {
            if ($user->spn < env('spn')) {
                return ApiResponse::respSpinOk(($user->spn - env('spn')), env('spn'), env('SPIN_INTERVAL'));
            } else {
                return ApiResponse::respError(ApiResponse::getResponseMsg('today_task_limit_completed'));
            }
        } else if ($taskId == 2) {
            if ($user->math < env('mathLimit')) {
                return ApiResponse::respSpinOk(($user->math - env('mathLimit')), env('mathLimit'), env('QUIZ_INTERVAL'));
            } else {
                return ApiResponse::respError(ApiResponse::getResponseMsg('today_task_limit_completed'));
            }
        } else if ($taskId == 3) {
            if ($user->scratch < env('scratch')) {
                return response([
                    'count' => ($user->scratch - env('scratch')),
                    'limit' => env('scratch'),
                    'data' => env('scratch_coin'),
                    'interval' => env('SCRATCH_INTERVAL'),
                    'code' => 201
                ]);
            } else {
                return ApiResponse::respError(ApiResponse::getResponseMsg('today_task_limit_completed'));
            }
        }
    }

    public static function getWebTask($uid)
    {
        $webLimit = Users::where('uid', $uid)->value('web');

        $limit = (int) env('web_limit', 10);
        $avail = $limit - (int) $webLimit;

        if ($avail <= 0) {
            return [];
        }

        $data = DB::table('weblink')
            ->leftJoin('task', function ($join) use ($uid) {
                $join->on('weblink.id', '=', 'task.task_id')
                    ->where('task.user_id', '=', $uid)
                    ->where('task.type', '=', 4);
            })
            ->whereNull('task.task_id')
            ->where('weblink.status', 0)
            ->select(
                'weblink.id',
                'weblink.title',
                'weblink.url',
                'weblink.status',
                'weblink.point',
                'weblink.browser_type',
                'weblink.timer'
            )
            ->orderByDesc('weblink.id')
            ->limit($avail)
            ->get();

        return $data;
    }

    public static function getVideoTask($uid)
    {
        $videoLimit = Users::where('uid', $uid)->value('video');
        $limit = (int) env('video_limit', 10);
        $avail = $limit - (int) $videoLimit;

        if ($avail <= 0) {
            return [];
        }

        $data = DB::table('youtube_video')
                ->leftJoin('task', function ($join) use ($uid) {
                    $join->on('youtube_video.id', '=', 'task.task_id')
                            ->where('task.user_id', '=', $uid)
                            ->where('task.type', '=', 1);
                })
                ->whereNull('task.task_id')
                ->where('youtube_video.status', 0)
                ->select(
                    'youtube_video.id',
                    'youtube_video.url',
                    'youtube_video.video_id',
                    'youtube_video.browser_type',
                    'youtube_video.title',
                    'youtube_video.timer',
                    'youtube_video.status',
                    'youtube_video.point'
                )
                ->orderByDesc('youtube_video.id')
                ->limit($avail)
                ->get();

        return $data;
    }

    public function offers()
    {
        $lang = (request()->header('lang') == null || request()->header('lang') == '') ? 'en' : request()->header('lang');
        $offers = CacheManager::getOffersByLang($lang);
        if ($offers) {
            return response(['data' => $offers, 'code' => 201]);
        } else {
            return response(['data' => $this->getResponseMsg('data_not_found'), 'code' => 404]);
        }
    }

    public function games()
    {
        $data = CacheManager::getGames();
        if ($data) {
            return response(['data' => $data, 'success' => 1]);
        } else {
            return response(['message' => $this->getResponseMsg('data_not_found'), 'success' => 0]);
        }
    }

    public function sldiebanner()
    {
        $data = CacheManager::getSliderBanner();
        if ($data) {
            return response(['data' => $data, 'success' => 1]);
        } else {
            return response(['data' => $this->getResponseMsg('data_not_found'), 'success' => 0]);
        }
    }


    function get_global_msg($id)
    {
        return response(DB::table('global_msg')->where(['user_id' => $id])->limit(1)->orderBy('id', 'DESC')->get());
    }

    function global_msg_update($id)
    {
        if (DB::table('global_msg')->where('id', $id)->count() == 1) {
            DB::table('global_msg')->where('id', $id)->delete();
        }
        return response(['code' => 201]);
    }

    function get_social_link()
    {
        return response(CacheManager::getSocialLink());
    }

    function get_refer_list($refid)
    {
        $total = Users::where('from_refer', '=', $refid)->count();
        $today = DB::table('customer')->where('from_refer', '=', $refid)->whereDate('inserted_at', date('Y-m-d'))->count();
        if ($total > 0) {
            return response(['total' => $total, 'today' => $today, 'data' => DB::table('customer')->where('from_refer', '=', $refid)->select('name', 'profile', 'inserted_at')->limit(50)->get(), 'success' => 1]);
        } else {
            return response(['data' => [], 'success' => 0]);
        }
    }


    function leaderboard()
    {
        $data = DB::select("SELECT customer.name,customer.profile,customer.balance from customer ORDER BY balance+0 DESC Limit 30");
        return $data;
    }
}
