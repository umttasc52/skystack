<?php

namespace App\Http\Controllers;

use App\Models\AdNetwork;
use App\Models\Slider;
use App\Services\CacheManager;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use DataTables;
use Illuminate\Support\Facades\Storage;
use Illuminate\Support\Facades\Validator;

class AdController extends Controller
{
    public function index()
    {
        $networks = DB::table('ad_network')->get();
        return view('ads.index', compact('networks'));
    }

    function edit($id)
    {
        $ad = DB::table('ad_network')->where('id', $id)->first();
        return view('ads.edit', compact('ad'));
    }

    public function taskAd_index()
    {
        $networks   = DB::table('ad_network')->where('status', 1)->get();
        $data = DB::table('setting')->where('id', 1)
            ->select('active_ad', 'deactive_ad', 'banner', 'banner_id', 'inter', 'inter_id', 'native', 'native_id', 'nativeCount', 'ad_not_load_credit', 'interstital_count')->first();

        $activeKeys   = json_decode($data->active_ad,   true) ?: [];
        $disabledKeys = json_decode($data->deactive_ad, true) ?: [];

        $allItems = collect();
        foreach ($networks as $network) {
            $allItems->push((object)[
                'key'   => $network->ad_id . '_r',
                'label' => $network->title . ' (Rewarded Ad)',
            ]);
            $allItems->push((object)[
                'key'   => $network->ad_id . '_i',
                'label' => $network->title . ' (Interstitial Ad)',
            ]);
        }

        $activeItems = $allItems
            ->filter(function ($item) use ($activeKeys) {
                return in_array($item->key, $activeKeys, true);
            })
            ->sortBy(function ($item) use ($activeKeys) {
                return array_search($item->key, $activeKeys);
            });


        $disabledItems = $allItems
            ->filter(function ($item) use ($activeKeys) {
                return ! in_array($item->key, $activeKeys, true);
            })
            ->sortBy(function ($item) use ($disabledKeys) {
                return array_search($item->key, $disabledKeys);
            });

        // 6) Pass to view
        return view('ads.task-ad', compact('activeItems', 'disabledItems', 'networks', 'data'));
    }

    function update(Request $request)
    {
        $ad=AdNetwork::find($request->id);
        if($request->app_id){
            $ad->app_id=$request->app_id;
        }
        if($request->banner_id){
            $ad->banner_id=$request->banner_id;
        }
        if($request->inter_id){
            $ad->inter_id=$request->inter_id;
        }
        if($request->native_id){
            $ad->native_id=$request->native_id;
        }
        if($request->reward_id){
            $ad->reward_id=$request->reward_id;
        }

        $ad->status=$request->status;
        $ad->save();
            CacheManager::clearAds();
        return redirect('/ads/networks')->with('success', 'Update Successfully');
    }

    function update_task_ad(Request $request)
    {
        DB::table('setting')
            ->where('id', 1)
            ->update([
                'interstital_count' => $request->interstital_count,
                'nativeCount' => $request->nativeCount,
                'banner' => $request->banner,
                'banner_id' => ($request->banner > 0) ? DB::table('ad_network')->where('id', $request->banner)->select('banner_id')->first()->banner_id : null,
                'inter' => $request->inter,
                'inter_id' => ($request->inter > 0) ? DB::table('ad_network')->where('id', $request->inter)->select('inter_id')->first()->inter_id : null,
                'native' => $request->native,
                'native_id' => ($request->native > 0) ? DB::table('ad_network')->where('id', $request->native)->select('native_id')->first()->native_id : null,
                'ad_not_load_credit' => $request->ad_not_load_credit,
            ]);
            CacheManager::clearConfig();
            CacheManager::clearAds();
        return redirect('ads/task-ad')->with('success', 'Ad Setting Update Successfully');
    }

    public function toggleUnified(Request $req)
    {
        if ($req->has('active') && $req->has('disabled')) {
            $active   = $req->input('active',   []);
            $disabled = $req->input('disabled', []);

            // Persist active list (status=1 + ordering)
            foreach ($active as $position => $id) {
                DB::table('setting')
                    ->where('id', 1)
                    ->update([
                        // assuming your columns are named like this:
                        'active_ad'   => json_encode($active),
                        'deactive_ad' => json_encode($disabled)
                    ]);
                break; // we only need one update since we're storing JSON blobs
            }
               CacheManager::clearAds();
            CacheManager::clearConfig();
            return response()->json(['success' => true]);
        }
    }
}
