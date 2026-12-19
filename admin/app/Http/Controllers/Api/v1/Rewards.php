<?php

namespace App\Http\Controllers\Api\v1;

use App\Http\Controllers\Controller;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Image;
use App\Models\Users;
use App\Models\TaskApi;
use App\Models\Video;
use App\Models\Weblink;
use Carbon\Carbon;
use App\Http\Controllers\Auth;
use App\Services\CacheManager;
use Illuminate\Filesystem\Cache;

class Rewards extends Controller
{
    public static function daily($uid)
    {
        $user = Users::where('uid', $uid)
            ->select('cust_id', 'uid', 'dcheck', 'balance')->first();

        if (!$user) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('user_not_found'));
        }

        if ($user->dcheck != date('Y-m-d')) {
            DB::beginTransaction();
            try {
                $coin = env('daily', 0);
                $total = $user->balance + $coin;

                Users::where('uid', $uid)->update([
                    'dcheck'  => date('Y-m-d'),
                    'balance' => DB::raw("balance + {$coin}"),
                ]);
                Helper::insActivity('daily', $coin, $total, $uid);

                DB::commit();
                return ApiResponse::respOk($coin . ' ' . ApiResponse::getResponseMsg('bonus_received'), round($total));
            } catch (\Exception $e) {
                DB::rollback();
                return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
            }
        } else {
            return ApiResponse::respError(ApiResponse::getResponseMsg('today_daily_bonus_already_claimed'));
        }
    }

    public static function creditSpin($uid, $taskId, $type)
    {
        $user = Users::where('uid', $uid)
                    ->select('cust_id', 'uid', 'balance', 'spn', 'math', 'scratch')
                    ->first();

        if (!$user) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('user_not_found'));
        }

        if ($type == 1) {

            if ($user->spn >= (int) env('spn')) {
                return ApiResponse::respError(ApiResponse::getResponseMsg('today_task_limit_completed'));
            }

            $spin = CacheManager::getSpinConfig();

            $validPositions = [
                $spin->position_1, $spin->position_2, $spin->position_3,
                $spin->position_4, $spin->position_5, $spin->position_6,
                $spin->position_7, $spin->position_8,
            ];

            if (!in_array($taskId, $validPositions)) {
                return ApiResponse::respError(ApiResponse::getResponseMsg('invalid_spin_position'));
            }

            DB::beginTransaction();
            try {
                $coin  = (int) $taskId;
                $total = $user->balance + $coin;

                Users::where('uid', $uid)->update([
                    'balance' => DB::raw("balance + {$coin}"),
                    'spn'     => DB::raw('spn + 1'),
                ]);

                Helper::insActivity('spn', $coin, $total, $uid);

                DB::commit();
                return ApiResponse::respOk(
                    $coin . ' ' . ApiResponse::getResponseMsg('bonus_received'),
                    round($total)
                );

            } catch (\Exception $e) {
                DB::rollBack();
                return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
            }

        } elseif ($type == 2) {

            if ($user->math >= (int) env('mathLimit')) {
                return ApiResponse::respError(ApiResponse::getResponseMsg('today_task_limit_completed'));
            }

            DB::beginTransaction();
            try {
                $coin  = (int) env('mathCoin');
                $total = $user->balance + $coin;

                Users::where('uid', $uid)->update([
                    'balance' => DB::raw("balance + {$coin}"),
                    'math'    => DB::raw('math + 1'),
                ]);

                Helper::insActivity('math', $coin, $total, $uid);

                DB::commit();
                return ApiResponse::respOk(
                    $coin . ' ' . ApiResponse::getResponseMsg('bonus_received'),
                    round($total)
                );

            } catch (\Exception $e) {
                DB::rollBack();
                return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
            }

        } else {

            if ($user->scratch >= (int) env('scratch')) {
                return ApiResponse::respError(ApiResponse::getResponseMsg('today_task_limit_completed'));
            }

            $scratchRange = explode(',', env('scratch_coin')); 
            $minCoin      = (int) ($scratchRange[0] ?? 1);
            $maxCoin      = (int) ($scratchRange[1] ?? 10);

            if ($taskId < $minCoin || $taskId > $maxCoin) {
                return ApiResponse::respError(ApiResponse::getResponseMsg('invalid_scratch_amount'));
            }

            DB::beginTransaction();
            try {
                $coin  = (int) $taskId;
                $total = $user->balance + $coin;

                Users::where('uid', $uid)->update([
                    'balance' => DB::raw("balance + {$coin}"),
                    'scratch' => DB::raw('scratch + 1'),
                ]);

                Helper::insActivity('scratch', $coin, $total, $uid);

                DB::commit();
                return ApiResponse::respOk(
                    $coin . ' ' . ApiResponse::getResponseMsg('bonus_received'),
                    round($total)
                );

            } catch (\Exception $e) {
                DB::rollBack();
                return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
            }
        }
    }

    public static function creditGame($uid, $taskId)
    {
        if (Helper::countTask(6, $taskId, $uid, date('Y-m-d'))) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('game_point_already_claimed'));
        }

        $user = Users::where('uid', $uid)
            ->select('cust_id', 'uid', 'balance')
            ->first();

        if (!$user) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('user_not_found'));
        }

        $game = DB::table('games')
            ->where('id', $taskId)
            ->select('coin', 'played_user')
            ->first();

        if (!$game) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('game_not_found'));
        }

        DB::beginTransaction();
        try {
            $coin  = (int) $game->coin;
            $total = $user->balance + $coin;

            Users::where('uid', $uid)->update([
                'balance' => DB::raw("balance + {$coin}"),
            ]);

            DB::table('games')->where('id', $taskId)->increment('played_user');

            Helper::insActivity('game', $coin, $total, $uid);
            Helper::taskLog(6, $taskId, $uid);

            DB::commit();
            return ApiResponse::respOk(
                $coin . ' ' . ApiResponse::getResponseMsg('bonus_received'),
                round($total)
            );
        } catch (\Exception $e) {
            DB::rollBack();
            return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
        }
    }

    public static function creditWeb($uid, $taskId)
    {
        $user = Users::where('uid', $uid)
            ->select('cust_id', 'uid', 'balance', 'web')
            ->first();

        if (!$user) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('user_not_found'));
        }

        if ($user->web >= (int) env('web_limit', 10)) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('today_no_task_left'));
        }

        $alreadyClaimed = TaskApi::where([
            'type'    => 4,
            'task_id' => $taskId,
            'user_id' => $uid,
        ])->exists();

        if ($alreadyClaimed) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('bonus_already_claimed'));
        }

        $web = Weblink::where('id', $taskId)->select('id', 'point')->first();

        if (!$web) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('task_not_found'));
        }

        DB::beginTransaction();
        try {
            $coin  = (int) $web->point;
            $total = $user->balance + $coin;

            Users::where('uid', $uid)->update([
                'balance' => DB::raw("balance + {$coin}"),
                'web'     => DB::raw('web + 1'),
            ]);

            Weblink::where('id', $taskId)->increment('views');

            Helper::insActivity('web', $coin, $total, $uid);
            Helper::taskLog(4, $taskId, $uid);

            DB::commit();
            return ApiResponse::respOk(
                $coin . ' ' . ApiResponse::getResponseMsg('bonus_received'),
                round($total)
            );
        } catch (\Exception $e) {
            DB::rollBack();
            return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
        }
    }

    public static function creditVideo($uid, $taskId)
    {
        $user = Users::where('uid', $uid)
            ->select('cust_id', 'uid', 'balance', 'video')
            ->first();

        if (!$user) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('user_not_found'));
        }

        if ($user->video >= (int) env('video_limit', 10)) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('today_no_task_left'));
        }

        $alreadyClaimed = TaskApi::where([
            'type'    => 1,
            'task_id' => $taskId,
            'user_id' => $uid,
        ])->exists();

        if ($alreadyClaimed) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('bonus_already_claimed'));
        }

        $vid = Video::where('id', $taskId)->select('id', 'point')->first();

        if (!$vid) {
            return ApiResponse::respError(ApiResponse::getResponseMsg('task_not_found'));
        }

        DB::beginTransaction();
        try {
            $coin  = (int) $vid->point;
            $total = $user->balance + $coin;

            Users::where('uid', $uid)->update([
                'balance' => DB::raw("balance + {$coin}"),
                'video'   => DB::raw('video + 1'),
            ]);

            Video::where('id', $taskId)->increment('views');

            Helper::insActivity('video', $coin, $total, $uid);
            Helper::taskLog(1, $taskId, $uid);

            DB::commit();
            return ApiResponse::respOk(
                $coin . ' ' . ApiResponse::getResponseMsg('bonus_received'),
                round($total)
            );
        } catch (\Exception $e) {
            DB::rollBack();
            return ApiResponse::respError(ApiResponse::getResponseMsg('something_went_wrong'));
        }
    }

    function submit_hotoffer(Request $req)
    {

        $srv = DB::table('hot_offer')->where('id', $req->id)->get();

        $cn = DB::table('hotoffer_data')->where(['task_id' => $req->id, 'user_id' => $req->uid])->count();

        if ($cn > 0) {
            return response()->json(['msg' => ApiResponse::getResponseMsg('offer_Already_Submited'), 'code' => 201]);
        }

        if ($srv[0]->task_limit > 0) {
            if ($srv[0]->views >= $srv[0]->task_limit) {
                return response()->json(['msg' => ApiResponse::getResponseMsg('Oops_you_are_late_offer_limit_has_been_completed'), 'code' => 202]);
            }
        }

        $user = DB::table('customer')->where('uid', $req->uid)->select('name')->first();

        if ($req->newimage) {
            $image = $req->newimage;
            $filenameWithExt = $image->getClientOriginalName();
            $filename = pathinfo($filenameWithExt, PATHINFO_FILENAME);
            $filename = preg_replace("/[^A-Za-z0-9 ]/", '', $filename);
            $filename = preg_replace("/\s+/", '-', $filename);
            $extension = $image->getClientOriginalExtension();
            $fileNameToStore = uniqid() . '_' . time() . '.' . $extension;
            $image_resize = Image::make($image->getRealPath());
            $image_resize->resize(300, 500);
            $image_resize->save('images/uploaded/' . $fileNameToStore);

            DB::table('hotoffer_data')->insert([
                'message' => $req->link,
                'task_id' => $req->id,
                'status' => 0,
                'image' => $fileNameToStore,
                'user_id' => $req->uid,
                'username' => $user->name,
                'title' => $srv[0]->title,
            ]);
        } else {
        }


        DB::table('hot_offer')->where('id', $req->id)->update(['views' => ($srv[0]->views + 1)]);

        if ($srv[0]->task_limit > 0) {
            if (($srv[0]->views + 1) >= $srv[0]->task_limit) {
                DB::table('hot_offer')->where('id', $req->id)->update(['status' => 2]);
            }
        }

        return response()->json(['msg' => ApiResponse::getResponseMsg('Offer_Submit_Successfully_Bonus_will_be_receive_after_verification'), 'code' => 201]);
    }
}
