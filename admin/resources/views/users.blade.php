@extends('layouts.main')
@section('title', 'Users')
@section('content')
    <!-- push external head elements to head -->
    @push('head')
        <link rel="stylesheet" href="{{ asset('plugins/DataTables/datatables.min.css') }}">

        <style>
            .action-dropdown {
                position: relative;
                display: inline-block;
            }

            .action-dropdown-toggle {
                padding: 8px 12px !important;
                background: rgba(100, 116, 139, 0.12) !important;
                color: #64748b !important;
                border: none !important;
                border-radius: 7px !important;
                font-size: 13px !important;
                font-weight: 600 !important;
                cursor: pointer;
                transition: all 0.2s;
                display: inline-flex;
                align-items: center;
                gap: 4px;
            }

            .action-dropdown-toggle:hover {
                background: #64748b !important;
                color: white !important;
            }

            .action-dropdown-menu {
                position: absolute;
                top: 100%;
                right: 0;
                margin-top: 4px;
                background: white;
                border: 1px solid #e5e7eb;
                border-radius: 10px;
                box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
                min-width: 160px;
                z-index: 1000;
                display: none;
                overflow: hidden;
            }

            .action-dropdown.active .action-dropdown-menu {
                display: block;
                animation: dropdownFadeIn 0.2s ease;
            }

            @keyframes dropdownFadeIn {
                from {
                    opacity: 0;
                    transform: translateY(-10px);
                }

                to {
                    opacity: 1;
                    transform: translateY(0);
                }
            }

            .action-dropdown-item {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 10px 14px;
                font-size: 13px;
                font-weight: 500;
                color: #374151;
                cursor: pointer;
                transition: all 0.15s;
                border: none;
                background: transparent;
                width: 100%;
                text-align: left;
            }

            .action-dropdown-item:hover {
                background: #f3f4f6;
            }

            .action-dropdown-item i {
                font-size: 14px;
                width: 18px;
            }

            .action-dropdown-item.text-success:hover {
                background: rgba(16, 185, 129, 0.1);
                color: #10b981;
            }

            .action-dropdown-item.text-info:hover {
                background: rgba(59, 125, 255, 0.1);
                color: #3b7dff;
            }

            .action-dropdown-item.text-dark:hover {
                background: rgba(17, 24, 39, 0.1);
                color: #111827;
            }

            .action-dropdown-item.text-danger:hover {
                background: rgba(239, 68, 68, 0.1);
                color: #ef4444;
            }

            .action-dropdown-divider {
                height: 1px;
                background: #e5e7eb;
                margin: 4px 0;
            }
        </style>
    @endpush


    <div class="container-fluid">
        <div class="page-header">
            <div class="row align-items-end">
                <div class="col-lg-8">
                    <div class="page-header-title">
                        <i class="ik ik-users bg-blue"></i>
                        <div class="d-inline">
                            <h5>{{ __('Users') }}</h5>
                            <span>{{ __('List of users') }}</span>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <nav class="breadcrumb-container" aria-label="breadcrumb">
                        <ol class="breadcrumb">
                            <li class="breadcrumb-item">
                                <a href="{{ route('dashboard') }}"><i class="ik ik-home"></i></a>
                            </li>
                            <li class="breadcrumb-item">
                                <a href="#">{{ __('Users') }}</a>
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
            <div class="col-md-12">
                <div class="card p-3">
                    <div class="card-header">
                        <h3>{{ __('Users') }}</h3>
                    </div>
                    <div class="card-body table-responsive">
                        <table id="user_table" class="modern-table table">
                            <thead>
                                <tr>
                                    <th>{{ __('s no.') }}</th>
                                    <th>{{ __('USER') }}</th>
                                    <th>{{ __('PHONE') }}</th>
                                    <th>{{ __('BALANCE') }}</th>
                                    <th>{{ __('STATUS') }}</th>
                                    <th>{{ __('JOINED') }}</th>
                                    <th>{{ __('Action') }}</th>
                                </tr>
                            </thead>
                            <tbody class="justify-content-center">
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
    @include('model')

    <!-- push external js -->
    @push('script')
        <script src="{{ asset('plugins/sweetalert/dist/sweetalert.min.js') }}"></script>
        <script src="{{ asset('plugins/DataTables/datatables.min.js') }}"></script>
        <script src="{{ asset('plugins/select2/dist/js/select2.min.js') }}"></script>
        <!--server side users table script-->
        <script src="{{ asset('js/layouts.js') }}"></script>

        <script>
            $("body").on("click", ".add-user-coin", function() {
                $("#updateCoinModel").modal('show');
                var current_object = $(this);
                var id = current_object.attr('data-id');
                console.log('user-coin-id ' + id);
                $("#coin_user_id").val(id);
            });

            $("body").on("click", ".update-profile", function() {
                $("#updateUserModel").modal('show');
                var current_object = $(this);
                var id = current_object.attr('data-id');

                $("#profile_icon").val(current_object.attr('profile'));
                $("#profile_username").val(current_object.attr('name'));
                $("#profile_phone").val(current_object.attr('phone'));
                $("#profile_email").val(current_object.attr('email'));
                $("#profile_password").val(current_object.attr('password'));
                $("#profile_user_id").val(id);

            });

            function toggleDropdown(button) {
                const dropdown = button.closest('.action-dropdown');
                const isActive = dropdown.classList.contains('active');

                document.querySelectorAll('.action-dropdown').forEach(d => {
                    d.classList.remove('active');
                });

                if (!isActive) {
                    dropdown.classList.add('active');
                }
            }

            document.addEventListener('click', function(e) {
                if (!e.target.closest('.action-dropdown')) {
                    document.querySelectorAll('.action-dropdown').forEach(d => {
                        d.classList.remove('active');
                    });
                }
            });
        </script>

        <script>
            var searchable = [];
            var selectable = [];

            var dTable = $('#user_table').DataTable({

                order: [],
                lengthMenu: [
                    [10, 25, 50, 100, -1],
                    [10, 25, 50, 100, "All"]
                ],
                processing: true,
                responsive: false,
                serverSide: true,
                processing: true,
                language: {
                    processing: '<i class="ace-icon fa fa-spinner fa-spin orange bigger-500" style="font-size:60px;margin-top:50px;"></i>'
                },
                scroller: {
                    loadingIndicator: false
                },
                pagingType: "full_numbers",
                dom: "<'row'<'col-sm-2'l><'col-sm-7 text-center'B><'col-sm-3'f>>tipr",
                ajax: {
                    url: 'user/get-list/0',
                    type: "get"
                },
                columns: [{
                        data: 'DT_RowIndex',
                        name: 'DT_RowIndex',
                        "searchable": false
                    },
                    {
                        data: 'name',
                        name: 'name',
                        "searchable": true
                    },
                    {
                        data: 'phone',
                        name: 'phone',
                        "searchable": true
                    }, // add column name
                    {
                        data: 'balance',
                        name: 'balance',
                        "searchable": true
                    },
                    {
                        data: 'status',
                        name: 'status',
                        "searchable": false
                    },
                    {
                        data: 'inserted_at',
                        name: 'inserted_at',
                        "searchable": true
                    },
                    {
                        data: 'action',
                        name: 'action',
                        "searchable": false
                    }

                ],
                buttons: [{
                        extend: 'copy',
                        className: 'btn-sm btn-info',
                        title: 'Users',
                        header: false,
                        footer: true,
                        exportOptions: {
                            // columns: ':visible'
                        }
                    },
                    {
                        extend: 'csv',
                        className: 'btn-sm btn-success',
                        title: 'Users',
                        header: false,
                        footer: true,
                        exportOptions: {
                            // columns: ':visible'
                        }
                    },
                    {
                        extend: 'excel',
                        className: 'btn-sm btn-warning',
                        title: 'Users',
                        header: false,
                        footer: true,
                        exportOptions: {
                            // columns: ':visible',
                        }
                    },
                    {
                        extend: 'pdf',
                        className: 'btn-sm btn-primary',
                        title: 'Users',
                        pageSize: 'A2',
                        header: false,
                        footer: true,
                        exportOptions: {
                            // columns: ':visible'
                        }
                    },
                    {
                        extend: 'print',
                        className: 'btn-sm btn-default',
                        title: 'Users',
                        // orientation:'landscape',
                        pageSize: 'A2',
                        header: true,
                        footer: false,
                        orientation: 'landscape',
                        exportOptions: {
                            // columns: ':visible',
                            stripHtml: false
                        }
                    }
                ]
            });
        </script>
    @endpush
@endsection
