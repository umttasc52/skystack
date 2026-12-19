@extends('layouts.main')
@section('title', 'Ads Setting')
@section('content')
    <!-- push external head elements to head -->
    @push('head')
        <link rel="stylesheet" href="{{ asset('plugins/select2/dist/css/select2.min.css') }}">
        <link rel="stylesheet" href="{{ asset('dist/css/switches.css') }}">
    @endpush


    <div class="container-fluid">
        <div class="page-header">
            <div class="row align-items-end">
                <div class="col-lg-8">
                    <div class="page-header-title">
                        <i class="ik ik-edit bg-blue"></i>
                        <div class="d-inline">
                            <h5>{{ __('Ads Setting') }}</h5>
                            <span>{{ __('') }}</span>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <nav class="breadcrumb-container" aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item">
                                <a href="{{ url('dashboard') }}"><i class="ik ik-home"></i></a>
                            </li>
                            <li class="breadcrumb-item">
                                <!-- <a href="#">{{ __('Add User') }}</a> -->
                            </li>
                        </ol>
                    </nav>
                </div>
            </div>
        </div>
        <div class="row">
            <!-- start message area-->
            @include('include.message')
            <!-- end message area-->
            <div class="col-12">
                <div class="row">
                    <div class="col-sm-12 col-md-6 col-lg-4">
                        {{-- Active Networks --}}
                        <div class="card rounded shadow p-4">
                            <h4 class="text-lg font-semibold mb-4 text-success">Active Ads</h4>
                            <ul id="active-networks" class="space-y-2">
                                @foreach ($activeItems as $item)
                                    <li data-id="{{ $item->key }}"
                                        class="flex items-center p-3 bg-green-50 border rounded cursor-move">
                                        {{ $item->label }}
                                    </li>
                                @endforeach
                            </ul>
                        </div>

                        {{-- Disabled Networks --}}

                    </div>
                    <div class="col-sm-12 col-md-6 col-lg-4">
                        <div class="card rounded shadow p-4">
                            <h4 class="text-lg font-semibold mb-4 text-danger">Available Ad Networks</h4>
                            <ul id="disabled-networks" class="space-y-2">
                                @foreach ($disabledItems as $item)
                                    <li data-id="{{ $item->key }}"
                                        class="flex items-center p-3 bg-gray-50 border rounded cursor-move">
                                        {{ $item->label }}
                                    </li>
                                @endforeach
                            </ul>
                        </div>
                    </div>

                    <div class="col-sm-12 col-md-6 col-lg-4 ">
                        <div class="col-md-12">
                            <div class="card ">
                                <div class="card-header">
                                    <h3>{{ __('Banner,Native,OnBack Button Ad Config') }}</h3>
                                </div>
                                <div class="card-body">
                                    <form action="/ads/task-ad/update" method="post">
                                    @csrf

                                    <div class="form-group row">
                                        <div class="col-sm-12">
                                            <label for="exampleInputPassword2"
                                                class="col-sm-12 col-form-label"><b>Banner</b> AdNetwork Type</label>
                                            <div class="col-sm-12">
                                                <select name="banner" class="form-control">
                                                    <option value="0" {{$data->banner == 0 ? 'selected' : '' }}>OFF</option>
                                                    @foreach ($networks as $item)
                                                        <option value="{{$item->ad_id}}" {{$item->ad_id == $data->banner ? 'selected' : '' }}>{{$item->title}}</option>
                                                    @endforeach
                                                </select>
                                            </div>
                                        </div>
                                    </div>

                                    <hr>
                                    <div class="form-group row">
                                        <div class="col-sm-12">
                                            <label for="exampleInputPassword2"
                                                class="col-sm-12 col-form-label"><b>Back Button</b> Interstital Ad Type</label>
                                            <div class="col-sm-12">
                                                <select name="inter" class="form-control">
                                                    <option value="0" {{$data->inter == 0 ? 'selected' : '' }}>OFF</option>
                                                    @foreach ($networks as $item)
                                                        <option value="{{$item->ad_id}}" {{$item->ad_id == $data->inter ? 'selected' : '' }}>{{$item->title}}</option>
                                                    @endforeach
                                                </select>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="form-group row">
                                        <div class="col-sm-12">
                                            <label for="exampleInputPassword2"
                                                class="col-sm-12 col-form-label">Interstital Ad Frequency</label>
                                            <div class="col-sm-12">
                                                <input type="number" name="interstital_count" class="form-control" value="{{$data->interstital_count}}" required>   
                                            </div>
                                        </div>
                                    </div>

                                    <hr>
                                    <div class="form-group row">
                                        <div class="col-sm-12">
                                            <label for="exampleInputPassword2"
                                                class="col-sm-12 col-form-label"><b>Native</b> Ad Type</label>
                                            <div class="col-sm-12">
                                                <select name="native" class="form-control">
                                                    <option value="0" {{$data->native == 0 ? 'selected' : '' }}>OFF</option>
                                                    @foreach ($networks as $item)
                                                        <option value="{{$item->ad_id}}" {{$item->ad_id == $data->native ? 'selected' : '' }}>{{$item->title}}</option>
                                                    @endforeach
                                                </select>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="form-group row">
                                        <div class="col-sm-12">
                                            <label for="exampleInputPassword2"
                                                class="col-sm-12 col-form-label">Native Ad After How Many Item</label>
                                            <div class="col-sm-12">
                                                <input type="number" name="nativeCount" class="form-control" value="{{$data->nativeCount}}" required>   
                                            </div>
                                        </div>
                                    </div>

                                    <hr>
                                    <div class="form-group row">
                                        <div class="col-sm-12">
                                            <label for="exampleInputPassword2"
                                                class="col-sm-12 col-form-label "><b>Without Ad Credit</b>
                                                Sometime ad not load so you want complete that time?</label>
                                            <div class="col-sm-12">
                                                <select name="ad_not_load_credit" class="form-control">
                                                    <option value="1" {{ $data->ad_not_load_credit == 1 ? 'selected' : '' }}>Yes</option>
                                                    <option value="0" {{ $data->ad_not_load_credit == 0 ? 'selected' : '' }}>No</option>
                                                </select>
                                            </div>
                                        </div>
                                    </div>

                                    <button type="submit"
                                        class="btn btn-primary btn-xl mr-2 float-right">{{ __('Update') }}</button>
                                    </form>

                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <!-- push external js -->
            @push('script')
                <script src="{{ asset('plugins/select2/dist/js/select2.min.js') }}"></script>
                <script src="{{ asset('js/form-advanced.js') }}"></script>
                <!--get role wise permissiom ajax script-->

                <script src="https://cdn.jsdelivr.net/npm/sortablejs@1.15.0/Sortable.min.js"></script>
                <script>
                    ['active-networks','disabled-networks'].forEach(id => {
                    new Sortable(document.getElementById(id), {
                        group: 'ads',
                        animation: 150,
                        onEnd: syncToggle
                    });
                    });

                    function syncToggle(evt) {
                    const activeIds = Array.from(
                        document.querySelectorAll('#active-networks li')
                    ).map(li => li.dataset.id);

                    const disabledIds = Array.from(
                        document.querySelectorAll('#disabled-networks li')
                    ).map(li => li.dataset.id);

                    fetch("{{ route('admin.networks.toggleUnified') }}", {
                        method: 'POST',
                        headers: {
                        'X-CSRF-TOKEN': '{{ csrf_token() }}',
                        'Content-Type': 'application/json'
                        },
                        body: JSON.stringify({
                        active:   activeIds,
                        disabled: disabledIds
                        })
                    })
                    .then(res => res.json())
                    .then(json => {
                        if (!json.success) {
                        location.reload();
                        }
                    });
                }
                </script>
            @endpush
        @endsection
