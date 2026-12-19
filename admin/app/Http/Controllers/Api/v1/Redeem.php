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
use App\Models\Redeem as RedeemModel;
use App\Models\Weblink;
use App\Models\Social;
use App\User;
use Carbon\Carbon;
use App\Http\Controllers\Auth;
use App\Services\CacheManager;
use Illuminate\Filesystem\Cache;

class Redeem extends Controller
{


    public function fetch_rewards()
    {
        $data = CacheManager::getRedeem();
        if ($data) {
            return response(['data' => $data, 'success' => 1]);
        } else {
            return response(['message' => $this->getResponseMsg('data_not_found'), 'success' => 0]);
        }
    }

    function getRedeemCat(){
        $data=CacheManager::getRedeemCat();
       return response(['data' => $data, 'success' => 1]);

    }

    public static function redeemNew($req)
    {
        $uid = $req['ex_id'];
        
        $rdm=RedeemModel::where('id',$req['id'])->first();
            
        if(!$rdm){
           return ApiResponse::respError('Oops this option currently not available'); 
        }
        
        $cat=RedeemCat::where('id',$req['x_'])->select('title')->first();
        
        if(!$cat){
           return ApiResponse::respError('Oops this option currently not available!'); 
        }
        
        $user = Users::find($uid);
        $currentcoin = $user->balance;
        
        if($user->status==1){
            return ApiResponse::respError($user->reason); 
        }

        if ($currentcoin >= $rdm->points) {
            $total = $currentcoin - $rdm->points;
            $user->balance = $total;
            $user->save();

            DB::table('recharge_request')
                ->insert([
                    'c_id'              =>       $rdm->cat,
                    'r_id'              =>       $req['id'],
                    'mobile_no'         =>       $req['ex'],
                    'amount'            =>       $rdm->points,
                    'type'              =>       $cat->title.' | '.$rdm->title,
                    'status'            =>       'Pending',
                    'user_id'           =>       $uid,
                    'orginal_amount'    =>       $rdm->pointvalue,
                    'detail'            =>       $rdm->description,
                    'date'              =>       Carbon::now()
                ]);


            DB::table('transaction')->insert([
                'tran_type' => 'debit',
                'user_id' => $uid,
                'amount' => $rdm->points,
                'type' => 'Redeem',
                'remained_balance' => $total,
                'remarks' => "Coin Withdrawal",
                'inserted_at'=>Carbon::now()
            ]);
            return ApiResponse::respOk(ApiResponse::getResponseMsg('redeem_successfully'), round($total));
        } else {
            return ApiResponse::respError(ApiResponse::getResponseMsg('not_enough_coin'));
        }
    }

    
    public function fetch_rewards_by_cat($id)
    {
        $data = DB::select('Select * from redeem where status=0 and cat=:cat order by points+0 ASC', ['cat' => $id]);
        if ($data) {
            return response(['data' => $data, 'success' => 1]);
        } else {
            return response(['message' => $this->getResponseMsg('data_not_found'), 'success' => 0]);
        }
    }


    public static function history($uid)
    {
        return DB::table('transaction')
                ->where('user_id', $uid)
                ->select('amount', 'remarks', 'type', 'inserted_at', 'tran_type')
                ->orderByDesc('id')
                ->limit(30)
                ->get();
    }

    public static function rewardHistory($uid)
    {
        return DB::table('recharge_request')
            ->leftjoin('redeem_cat','redeem_cat.id','=','recharge_request.c_id')
            ->where('user_id', $uid)
                ->select(
                    'request_id',
                    'type',
                    'amount',
                    'recharge_request.status',
                    'remarks',
                    'date',
                    'updated_at',
                    'redeem_cat.image'
                )
                ->orderByDesc('request_id')
                ->limit(10)
                ->get();
    }
}