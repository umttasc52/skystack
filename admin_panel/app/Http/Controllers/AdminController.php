<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Validator;
use Illuminate\Support\Facades\DB;
use App\User;
use App\Models\Users;
use App\Models\Video;
use App\Models\Weblink;
use App\Models\Redeem;
use App\Models\Apps;
use DataTables, Auth;
use Carbon\Carbon;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Str;
use Illuminate\Support\Facades\Hash;

class AdminController extends Controller
{
  
    public function __construct()
    {
        $this->middleware('auth');
    }


    public function indexAdmin()
    {
        return view('pages.admin-users');
    }

    public function List()
    {
        $data = User::get();

        return DataTables::of($data)
            ->addIndexColumn()
            ->addColumn('created_at', function ($data) {
                return date('d-m-Y', strtotime($data->created_at));;
            })
            ->addColumn('action', function ($data) {
              if($data->id>2){
                  return '<div class="table-actions">
                   <button type="button" class="btn btn-success edit-admin" data-id="' . $data->id . '"  ><i class="ik ik-edit"></i>Edit</button>
                  <button type="button" class="btn btn-danger remove-admin" data-id="' . $data->id . '"  ><i class="ik ik-trash"></i>Delete</button>
                </div>';
              }else{
                return '';
              }
            })
            ->rawColumns(['DT_RowIndex', 'created_at', 'action'])
            ->make(true);
    }

    public function store(Request $req)
    {
        $validator = Validator::make($req->all(), [
            'name' => 'required|string|between:4,15|regex:/^[\w ]+$/|unique:employees',
            'email' => 'required|string|email|max:40|unique:employees',
            'password' => 'required|string|min:3',
        ]);

        if ($validator->fails()) {
            return redirect('/admins')->with('error', $validator->errors()->first());
        }

        $user = new User;
        $user->name = $req->name;
        $user->email = $req->email;
        $user->password = Hash::make($req->password);
        $user->role_edit = $req->role_edit;
        $user->role_create = $req->role_create;
        $user->role_delete = $req->role_delete;
        $user->role_user = $req->role_user;
        $user->role_setting = $req->role_setting;
        $res = $user->save();

        if ($res) {
            return redirect('/admins')->with('success', 'Admin Created Successfully');
        } else {
            return redirect('/admins')->with('error', 'Something went wrong!');
        }
    }

	public function edit(User $id){
        return $id; 
    }
    
    public function updateAdmin(Request $req)
    {
        
        $user = User::find($req->id);
        $user->name = $req->name;
        $user->email = $req->email;
        $user->role_edit = $req->role_edit;
        $user->role_create = $req->role_create;
        $user->role_delete = $req->role_delete;
        $user->role_user = $req->role_user;
        $user->role_setting = $req->role_setting;
        if($req->password){
            $user->password = Hash::make($req->password);  
        }
        $res = $user->save();

        if ($res) {
            return redirect('/admins')->with('success', 'Admin Update Successfully');
        } else {
            return redirect('/admins')->with('error', 'Something went wrong!');
        }
    }

    public function index()
    {
        $offer=Cache::remember('count_offer_earn', 60,
            function () {
                return DB::select("SELECT SUM(earning) as income FROM offerwall_earing");
            }
        );

        $now = Carbon::now();

        $user=Cache::remember('count_user', 60,
            function () {
                return Users::count();
            }
        );

        $redeem=Cache::remember('count_redeem', 60,
            function () {
                return Redeem::count();
            }
        );

        $video=Cache::remember('count_video', 60,
            function () {
                return Video::count();
            }
        );

        $weblink=Cache::remember('count_weblink', 60,
            function () {
                return Weblink::count();
            }
        );

        $pending=Cache::remember('count_pending', 60,
            function () {
                return DB::table('recharge_request')->where('status', 'Pending')->count();
            }
        );

        $transaction=Cache::remember('count_transaction', 60,
            function () {
                return DB::table('transaction')->count();
            }
        );


        $complete=Cache::remember('count_complete', 60,
            function () {
                return DB::table('recharge_request')->where('status', 'Success')->count();
            }
        );

        $today=Cache::remember('count_active_today', 60,
            function () {
                return DB::table('customer')->where('td',date('Y-m-d'))->count();
            }
        );

        $week=Cache::remember('count_active_week', 60,
            function () {
                return DB::table('customer')->where('td', '>', Carbon::now()->startOfWeek())
                ->where('td', '<', Carbon::now()->endOfWeek())->count();
            }
        );


        $month=Cache::remember('count_active_month', 60,
            function () {
                return  DB::table('customer')
                    ->whereMonth('td', date('m'))
                    ->whereYear('td', date('Y'))
                    ->get(['name', 'td'])
                    ->count();;
            }
        );
            
        $userArrss = Cache::remember('all_user_count', 300,
                function () {
                    $allusercount= Users::select('uid','inserted_at')
                        ->get()
                        ->groupBy(function ($datess) {
                            if(Carbon::parse($datess->inserted_at)->format('Y')==Carbon::now()->year){
                                            return Carbon::parse($datess->inserted_at)->format('m');
                            }
                        });

                        $usermcountss = [];
                        $userArrss = [];
                    
                        foreach ($allusercount as $key => $value) {
                            $usermcountss[(int)$key] = count($value);
                        }
                    
                        $monthss = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
                    
                        for ($i = 1; $i <= 12; $i++) {
                            if (!empty($usermcountss[$i])) {
                                $userArrss[$i]['count'] = $usermcountss[$i];
                            } else {
                                $userArrss[$i]['count'] = 0;
                            }
                            $userArrss[$i]['month'] = $monthss[$i - 1];
                        }

                        return $userArrss;
                }
        );
            
        $today_coins=Cache::remember('today_coins', 40,
            function () {
                return DB::table('transaction')->where('tran_type','credit')->whereDate('inserted_at', Carbon::today())->sum('amount');
            }
        );

        $total_coins=Cache::remember('total_coins', 40,
            function () {
                return DB::table('transaction')->where('tran_type','credit')->sum('amount');
            }
        );

        $total_payout=Cache::remember('total_payout', 60,
            function () {
                return DB::table('recharge_request')->where('status','Success')->sum('amount');
            }
        );

        $pending_payout=Cache::remember('pending_payout', 60,
            function () {
                return DB::table('recharge_request')->where('status','Pending')->sum('amount');
            }
        );
        $new_today=Cache::remember('new_today', 60,
            function () {
                return DB::table('customer')->whereDate('inserted_at', Carbon::today())->count();
            }
        );

        $banned=Cache::remember('banned', 60,
            function () {
                return DB::table('customer')->where('status',1)->count();
            }   
        );

      
        return view(
            'pages.dashboard',
            [
                'today_coins' => $today_coins,
                'total_coins' => $total_coins,
                'total_payout' => $total_payout,
                'pending_payout' => $pending_payout,
                'new_today' => $new_today,
                'banned' => $banned, 
                'user' => $user,
                'redeem' => $redeem,
                'video' => $video,
                'weblink' => $weblink,
                'pending' => $pending,
                'transaction' => $transaction,
                'today' => $today,
                'week' => $week,
                'month' => $month,
                'complete' => $complete,
                'alluser'=>$userArrss,
                'offerwall_income' => $offer
            ]
        );
    }

    function taskStats(){
        $stats = [
            'spin_wheel'    => (int) (Users::getTaskCount('spn') ?? 0),
            'scratch_card'  => (int) (Users::getTaskCount('scratch') ?? 0),
            'math_quiz'     => (int) (Users::getTaskCount('math') ?? 0),
            'daily_check'   => (int) (Users::getOtherCount('dcheck') ?? 0),
            'visit_article' => (int) (Users::getTaskCount('web') ?? 0),
            'watch_video'   => (int) (Users::getTaskCount('video') ?? 0),
            'hotoffer'      => (int) (Users::getOtherCount('hotoffer') ?? 0),
            'offerwall'      => (int) (Users::getOtherCount('offerwall') ?? 0),
        ];

        return response()->json($stats);
      
    }
    
    public function admin()
    {
        $adminSetting=DB::table('admin_setting')->where('id',1)->get();
        
        if ($adminSetting[0]->api_key == null || $adminSetting[0]->offer_secret_key == null) {
            $apikey=null;
            $offerkey=null;
            ($adminSetting[0]->api_key == null) ? $apikey=Str::random(30) : $apikey=$adminSetting[0]->api_key;
            ($adminSetting[0]->offer_secret_key == null) ? $offerkey=Str::random(15) : $offerkey=$adminSetting[0]->offer_secret_key;
        
            DB::table('admin_setting')->where('id',1)->update(['api_key'=>$apikey,'offer_secret_key'=>$offerkey]);
 
            $adminSetting=DB::table('admin_setting')->where('id',1)->get();
       }
        

        $data = User::find(Auth::id());
        return view('pages.admin', ['data' => $data,'adminsetting'=>$adminSetting]);
    }

    public static function updateData($key, $value)
    {
        $path = base_path('.env');

        if (file_exists($path)) {

            file_put_contents($path, str_replace(
                $key . '=' . env($key),
                $key . '=' . $value,
                file_get_contents($path)
            ));
        }

        // \Artisan::call('config:cache');
        \Artisan::call('config:clear');
    }


    public function update(Request $req)
    {
        if ($req->type == "server") {
            $this->updateData('API_URL', $req->API_URL);
            return redirect('/admin-profile')->with('success', 'Update Successfully !!');
        } else {
            $user = User::find(Auth::id());

            if (!$user || !Hash::check($req->oldpass, $user->password)) {
                return redirect('/admin-profile')->with('error', 'Old Password Not Matched !!');
            } else {
                if ($req->newpas == $req->cnpas) {
                    $admin = User::find(Auth::id());
                    $admin->email = $req->email;
                    $admin->password = Hash::make($req->newpas);
                    $res = $admin->save();
                    if ($res) {
                        return redirect('/admin-profile')->with('success', 'Update Successfully !!');
                    } else {
                        return redirect('/admin-profile')->with('error', 'Error While Update Data !!');
                    }
                } else {
                    return redirect('/admin-profile')->with('error', 'New Password and Confirm Password Not Matched !!');
                }
            }
        }
    }
 
    public function destroy($id){
        User::where('id',$id)->delete();
        return 1;
    }
}
