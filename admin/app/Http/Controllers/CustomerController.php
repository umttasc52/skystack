<?php

namespace App\Http\Controllers;

use App\Models\Users;
use Illuminate\Http\Request;
use DataTables, Auth;
use Illuminate\Support\Facades\DB;
use Carbon\Carbon;
use App\Http\Controllers\Fun;
use Illuminate\Support\Facades\Hash;


class CustomerController extends Controller
{
    /**
     * Display a listing of the resource.
     *
     * @return \Illuminate\Http\Response
     */
    public function index()
    {
        return view('users');
    }

    public function bannedindex()
    {
        return view('pages.ban-users');
    }



    public function getUserList($status)
    {
        if ($status == 0) {
            $data  = Users::query()->where('status', '=', $status)->select('uid', 'name', 'ip', 'refferal_id', 'email', 'phone', 'profile', 'balance', 'status', 'inserted_at')->orderBy('cust_id', 'DESC');
        } else {
            $data  = Users::query()->where('status', '=', $status)->select('uid', 'name', 'ip', 'refferal_id', 'email', 'phone', 'profile', 'balance', 'status', 'inserted_at', 'reason', 'banned_time')->orderBy('cust_id', 'DESC');
        }

        return Datatables::eloquent($data)
            ->addIndexColumn()
            ->addColumn('phone', function ($data) {
                return $data->phone ?? '--';
            })
            ->addColumn('inserted_at', function ($data) {
                return date('d-m-Y', strtotime($data->inserted_at));
            })
            ->addColumn('name', function ($data) {
               $profile = '';

            if ($data->profile != null && !empty($data->profile)) {
                if (str_contains($data->profile, 'http')) {
                    $profile = '<img src="'.$data->profile.'" alt="'.$data->name.'" class="avatar-img" style="width: 40px; height: 40px; object-fit: cover; border-radius: 10px;">';
                } else {
                    $profile = '<img src="'.url('images/user/'.$data->profile).'" alt="'.$data->name.'" class="avatar-img" style="width: 40px; height: 40px; object-fit: cover; border-radius: 10px;">';
                }
            } else {
                $nameParts = explode(' ', trim($data->name));
                $initials = '';
                
                if (count($nameParts) >= 2) {
                    $initials = strtoupper(substr($nameParts[0], 0, 1) . substr($nameParts[count($nameParts) - 1], 0, 1));
                } else {
                    $initials = strtoupper(substr($data->name, 0, 2));
                }
                
                $colors = [
                    ['from' => '#3b7dff', 'to' => '#7c4dff'],
                    ['from' => '#10b981', 'to' => '#00bfa5'],
                    ['from' => '#f59e0b', 'to' => '#f97316'],
                    ['from' => '#f7295a', 'to' => '#ec4899'],
                    ['from' => '#6366f1', 'to' => '#8b5cf6'],
                ];
                
                $colorIndex = ord($data->name[0]) % count($colors);
                $color = $colors[$colorIndex];
                
                $profile = '<div style="
                    width: 40px;
                    height: 40px;
                    background: linear-gradient(135deg, '.$color['from'].', '.$color['to'].');
                    color: white;
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    border-radius: 10px;
                    font-weight: 800;
                    font-size: 14px;
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
                ">'.$initials.'</div>';
            }
                return '<div class="user-profile-cell">
                                <div class="user-avatar">
                                ' . $profile . '
                                </div>
                                <div class="user-info">
                                    <div class="user-name">' . $data->name . '</div>
                                    <div class="user-email" data-tooltip="Click to view">' . $data->email . '</div>
                                </div>
                            </div>';
            })

            ->addColumn('status', function ($data) {
                $status = $data->status;
                if ($status == 0) {
                    return '<span class="status-badge status-active m-1 status" id="0" data-id="' . $data->uid . '">Active</span>';
                } else {
                    return '<span class="status-badge status-inactive m-1 status" id="1" data-id="' . $data->uid . '">Banned</span>';
                }
            })
            ->addColumn('action', function ($data) {
                return '<div class="action-dropdown">
                        <button class="action-dropdown-toggle" onclick="toggleDropdown(this)">
                            <i class="ik ik-more-vertical"></i>
                            <span>Actions</span>
                        </button>
                    <div class="action-dropdown-menu">
                        <button class="action-dropdown-item text-info add-user-coin" 
                                data-id="' . $data->uid . '">
                            <i class="ik ik-plus"></i>
                            <span>Update Coin</span>
                        </button>
                        
                        <a href="/user/track/' . $data->uid . '" style="text-decoration: none; color: inherit;">
                            <button class="action-dropdown-item text-dark tr" 
                                    data-id="' . $data->uid . '">
                                <i class="ik ik-activity"></i>
                                <span>Track Activity</span>
                            </button>
                        </a>
                        <a href="/users/invited-users/' . $data->refferal_id . '" style="text-decoration: none; color: inherit;">
                            <button class="action-dropdown-item text-primary tr" 
                                    data-id="' . $data->uid . '">
                                <i class="ik ik-activity"></i>
                                <span>Referral Activity</span>
                            </button>
                        </a>
                        
                        <div class="action-dropdown-divider"></div>
                        
                        <button class="action-dropdown-item text-danger remove-user" 
                                data-id="' . $data->uid . '">
                            <i class="ik ik-trash-2"></i>
                            <span>Delete User</span>
                        </button>
                    </div>
                    
                </div>';
            })
            ->rawColumns(['DT_RowIndex', 'inserted_at','phone', 'status', 'action', 'name'])
            ->toJson();
    }

    public function getInvitedUser($refid)
    {
        $data  = Users::query()->where('from_refer', '=', $refid)->orderBy('cust_id', 'DESC');

        return Datatables::eloquent($data)
            ->addIndexColumn()
            ->addColumn('inserted_at', function ($data) {
                return date('d-m-Y', strtotime($data->inserted_at));
            })

            ->addColumn('profile', function ($data) {
                if ($data->profile != null) {

                    if (str_contains($data->profile, 'http') == true) {
                        return '<a href="' . url($data->profile) . '" target="blank"><img src="' . url($data->profile) . '" alt="" width="60" height="60" class="img-fluid img-80"></a>';
                    } else {
                        return '<a href="' . url('images/user/' . $data->profile) . '" target="blank"><img src="' . url('images/user/' . $data->profile) . '" alt=""  class="img-fluid img-80" width="60" height="60"></a>';
                    }
                } else {
                    return '<a href="' . url('img/user3.jpg') . '" target="blank"><img src="' . url('img/user3.jpg') . '" alt="" width="60" height="60" class="img-fluid img-80"></a>';
                }
            })
            ->addColumn('status', function ($data) {
                $status = $data->status;
                if ($status == 0) {
                    return '<span class="badge badge-success m-1 status" id="1" data-id="' . $data->uid . '">Active</span>
                        ';
                } else {
                    return '<span class="badge badge-danger m-1 status" id="0" data-id="' . $data->uid . '">Blocked</span>';
                }
            })
            ->addColumn('action', function ($data) {
                return '<div class="table-actions compact-mode">
                        <button type="button" class="btn btn-success update-profile" data-id="' . $data->uid . '" name="' . $data->name . '" email="' . $data->email . '" password="' . $data->password . '" profile="' . $data->profile . '" phone="' . $data->phone . '" ><i class="ik ik-edit"></i>Edit Profile</button>
                        <button type="button" class="btn btn-info add-user-coin" data-id="' . $data->uid . '" ><i class="ik ik-plus"></i>Update Coin</button>
                        <a href="/user/track/' . $data->uid . '"><button type="button" data-id="' . $data->uid . '" class="btn btn-dark tr"><i class="ik ik-activity"></i>Track</button></a>
                        <button type="button" class="btn btn-danger remove-user" data-id="' . $data->uid . '" ><i class="ik ik-trash"></i>Delete</button>
                            </div>';
            })
            ->rawColumns(['DT_RowIndex', 'inserted_at', 'status', 'action', 'profile'])
            ->toJson();
    }

    function viewInvitedUser($refid)
    {
        $total = Users::where('from_refer', '=', $refid)->count();
        $user = Users::where('refferal_id', $refid)->first();
        return view('pages.invited-user', [
            'total' => $total,
            'user' => $user,
            'fromrefer' => Users::where('refferal_id', $user->from_refer)->select('name', 'uid')->first()
        ]);
    }


    function update(Request $req)
    {

        if (auth()->user()->role_edit == 'false') {
            return redirect('/users')->with('error', env('permission_msg'));
        }

        switch ($req->type) {

            case 'update_coin':

                $user = Users::find($req->id);
                $coin = $req->coin;

                if ($req->coin_type == 'debit') {
                    if ($user->balance >= $coin) {
                        $total = $user->balance - $coin;
                        $user->balance = $total;
                    } else {
                        return redirect('/users')->with('error', 'Not Enough Coin in Wallet to Deduct.');
                    }
                } else {
                    $total = $user->balance + $coin;
                    $user->balance = $total;
                }

                $res = $user->save();
                if ($res) {
                    DB::table('transaction')
                        ->insert([
                            'tran_type' => $req->coin_type,
                            'user_id' => $req->id,
                            'amount' => $coin,
                            'type' => 'Coin ' . $req->type,
                            'remained_balance' => $total,
                            'inserted_at' => Carbon::now(),
                            'remarks' => $req->remark
                        ]);
                    return redirect('/users')->with('success', 'User Wallet Updated');
                } else {
                    return redirect('/users')->with('error', 'Technical Error.');
                }

                break;

            case 'profile':

                if ($req->icon) {
                    $filename =  Fun::StoreImage("images/user/", "icon", 200, 200, $req, true);
                    if ($filename == null) {
                        return redirect('/users')->with('error', 'Technical Error in Image Upload');
                    }
                } else {
                    $filename = $req->oldicon;
                }

                $user = Users::find($req->id);
                $user->name = $req->name;
                $user->email = $req->email;
                $user->phone = $req->phone;
                $user->profile = $filename;
                if ($user->password != $req->password) {
                    $user->password = Hash::make($req->password);
                }
                $res = $user->save();

                if ($res) {
                    return redirect('/users')->with('success', 'Profile Update Successfuly');
                } else {
                    return redirect('/users')->with('error', 'Technical Error');
                }

                break;
        }
    }


    function submit_delete_account_request(Request $req)
    {

        if ($req->username == null || $req->email == null) {
            return 'Please Fill All Required details';
        }

        if (DB::table('customer')->where('email', $req->email)->count() == 0) {
            return 'No Account Exist with this email.';
        }

        if (DB::table('account_delete_request')->where('email', $req->email)->count() == 0) {
            return 'Account delete request already submiited.';
        }

        DB::table('account_delete_request')->insert(['email' => $req->emai, 'username' => $req->username, 'remark' => $req->remark]);

        return 'Account delete request submit successfully.';
    }

    public function status(Request $request)
    {
        if (auth()->user()->role_user == 'false') {
            return redirect('/users')->with('error', env('permission_msg'));
        }

        $user = Users::find($request->id);
        $user->status = $request->status;
        $user->reason = $request->reason;
        $res = $user->save();
        if ($res) {
            return redirect('/users')->with('success', 'Account Status Updated !');
        } else {
            return redirect('/users')->with('error', 'technical Error !');
        }
    }

    /**
     * Remove the specified resource from storage.
     *
     * @param  \App\Models\Customer  $customer
     * @return \Illuminate\Http\Response
     */
    public function destroy($id)
    {
        if (auth()->user()->role_delete == 'false') {
            return env('permission_msg');
        }
        DB::table('transaction')->where('user_id', $id)->delete();
        DB::table('recharge_request')->where('user_id', $id)->delete();
        DB::table('offerwall_earing')->where('user_id', $id)->delete();
        DB::table('hotoffer_data')->where('user_id', $id)->delete();
        Users::find($id)->delete();
        return 1;
    }
}
